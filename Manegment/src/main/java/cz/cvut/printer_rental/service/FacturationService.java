package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.PDFGenerator.PDFGenerator;
import cz.cvut.printer_rental.dao.InvoiceDao;
import cz.cvut.printer_rental.dao.PrinterStateCopyDao;
import cz.cvut.printer_rental.dao.ServiceRecordDao;
import cz.cvut.printer_rental.model.*;
import cz.cvut.printer_rental.utils.InvoiceNumberGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class FacturationService {

  private static final Logger logger = LoggerFactory.getLogger(FacturationService.class);

  private final InvoiceDao invoiceDao;
  private final PrinterStateCopyDao printerStateCopyDao;
  private final ServiceRecordDao serviceRecordDao;

  private final PrinterService printerService;
  private final ServiceRecordService serviceRecordService;
  private final QuarterYearService quarterYearService;

  private final InvoiceNumberGenerator invoiceNumberGenerator;
  private final PDFGenerator pdfGenerator;
  @Autowired
  public FacturationService(
          InvoiceDao invoiceDao,
          PrinterStateCopyDao printerStateCopyDao,
          ServiceRecordDao serviceRecordDao,
          PrinterService printerService,
          ServiceRecordService serviceRecordService,
          QuarterYearService quarterYearService,
          InvoiceNumberGenerator invoiceNumberGenerator,
          PDFGenerator pdfGenerator
  ) {
    this.invoiceDao = invoiceDao;
    this.printerStateCopyDao = printerStateCopyDao;
    this.serviceRecordDao = serviceRecordDao;
    this.printerService = printerService;
    this.serviceRecordService = serviceRecordService;
    this.quarterYearService = quarterYearService;
    this.invoiceNumberGenerator = invoiceNumberGenerator;
    this.pdfGenerator = pdfGenerator;
  }
  /**
   * Calculates and updates the state of a given invoice by processing related printers and service records.
   * This method retrieves the existing invoice, validates it, removes old printer state copies, calculates
   * new ones for the associated customer's printers, and updates the invoice's total price and creation date.
   *
   * @param invoiceId the ID of the invoice to be calculated
   * @throws IllegalAccessException if the invoice is not marked as actual
   * @throws NullPointerException if the invoice or customer associated with the given ID cannot be found
   */
  @Transactional
  public void calculateInvoicePrinters(Integer invoiceId) throws IllegalAccessException {
    try {
      // Find Invoice
      Invoice invoice = invoiceDao.find(invoiceId);
      Objects.requireNonNull(invoice);
      if (!invoice.isActual()) {
        throw new IllegalAccessException("Invoice is not actual");
      }

      // Delete old PrinterStateCopies
      List<PrinterStateCopy> oldPrinterStateCopies = invoice.getPrinterStateCopies();
      if (oldPrinterStateCopies != null && !oldPrinterStateCopies.isEmpty()) {
        oldPrinterStateCopies.forEach(printerStateCopyDao::remove);
      }

      // Get Customer and Printers
      Customer customer = invoice.getCustomer();
      Objects.requireNonNull(customer);
      List<Printer> customersPrinters = customer.getPrinters();
      if (customersPrinters == null) {
        logger.warn("Customer {} has no printers", customer.getId());
        invoice.setTotalPrice(BigDecimal.ZERO);
        invoice.setDateOfCreation(LocalDateTime.now());
        invoiceDao.update(invoice);
        return;
      }

      // Make printerStateCopies
      List<PrinterStateCopy> printerStateCopies = customersPrinters.stream()
          .map(PrinterStateCopy::new)
          .toList();

      // Save PrinterStetsCopies and set
      printerStateCopies.forEach(printerStateCopyDao::persist);
      invoice.setPrinterStateCopies(new ArrayList<>(printerStateCopies));
//      ADD total price of copy
      BigDecimal sum = printerStateCopies.stream()
          .map(PrinterStateCopy::getTotalPrice)
          .reduce(BigDecimal.ZERO, BigDecimal::add);

      try {
      /*  sum += BigDecimal.valueOf(serviceRecordDao.findByInvoice(invoice).stream()
            .peek(serviceRecordService::calculateTotalPrice)
            .mapToDouble(ServiceRecord::getTotalPrice)
            .sum());
      */
        serviceRecordDao.findByInvoice(invoice).forEach(serviceRecordService::calculateTotalPrice);
        sum.add( BigDecimal.valueOf(
                serviceRecordDao.findByInvoice(invoice).stream()
                        .mapToDouble(ServiceRecord::getTotalPrice)
                        .sum()
        ));

      } catch (Exception e) {
        logger.warn("No Service Record in invoice {} for customer {}", invoice.getId(), invoice.getCustomer().getId());
      }

      invoice.setTotalPrice(sum);
      invoice.setDateOfCreation(LocalDateTime.now());
      invoiceDao.update(invoice);
      System.out.println(invoice.toString());
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Closes the current invoice by marking it as inactive, setting its invoice number,
   * and updating its creation date. Subsequently, a new invoice is generated for the
   * associated customer, updated with the next quarter year, and persisted in the system.
   * The method also establishes printer counts for the customer's printers and generates
   * a PDF for the closed invoice.
   *
   * @param invoiceId the unique identifier of the invoice to be closed
   *                  and used as a reference for generating the new invoice
   *   CLOSE INVOICE
   *  SET INVOICE NUMBER
   *  GENERATE NEW INVOICE AND SET TO CUSTOMER
   *  ESTABLISH PRINTERS COUNTS TOTAL = CURRENT
   *  This function close Invoice at current state Set new Invoice to preview
   *  customer and establish his Printers
   */
  @Transactional
  public void closeInvoiceResetPrintersGeneratePDF(Integer invoiceId) {
    try {
      // Find Invoice
      Invoice invoice = invoiceDao.find(invoiceId);
      Objects.requireNonNull(invoice);

      // Close Current Invoice
      invoice.setActual(false);
      if(invoice.getInvoiceNumber() == null){
        invoice.setInvoiceNumber(invoiceNumberGenerator.generateInvoiceNumber(invoice));
      }
      invoice.setDateOfCreation(LocalDateTime.now());
      invoiceDao.update(invoice);

      // Create new and set Customer
      Customer customer = invoice.getCustomer();
      Invoice newInvoice = new Invoice(customer);

      // Save NEW Invoice
      newInvoice.setQuarterYear(quarterYearService.getNextQuarterYear(invoice.getQuarterYear()));
      invoiceDao.persist(newInvoice);

      // ESTABLISH Customers PRINTERS
      List<Printer> customersPrinters = customer.getPrinters();
      if (customersPrinters != null) {
        customersPrinters.forEach(printerService::establishCounts);
      }
//      GENERATE PDF
      pdfGenerator.generatePDF(invoice);

    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }
}
