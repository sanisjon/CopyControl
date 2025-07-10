package cz.cvut.printer_rental;

import cz.cvut.printer_rental.PDFGenerator.PDFGenerator;
import cz.cvut.printer_rental.dao.*;
import cz.cvut.printer_rental.service.*;
import cz.cvut.printer_rental.model.*;
import cz.cvut.printer_rental.utils.InvoiceNumberGenerator;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Order(2)
@Component
public class DataLoader implements CommandLineRunner {

  private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

  private final CustomerService customerService;

  private final PrinterService printerService;

  private final ModelService modelService;

  private final BrandService brandService;

  private final SparePartService sparePartService;

  private final InvoiceService invoiceService;

  private final QuarterYearService quarterYearService;

  private final FacturationService facturationService;

  private final RepairItemService repairItemService;
  private final MailQueueService mailQueueService;
  private final InvoicePDFService invoicePDFService;
  private final PrinterServiceFacade printerServiceFacade;
  private final ServiceRecordService serviceRecordService;
  private final InvoiceNumberGenerator invoiceNumberGenerator;
  private final PDFGenerator pdfGenerator;
  @Autowired
  public DataLoader(CustomerService customerService, PrinterService printerService, ModelService modelService,
                    BrandDao brandDao, BrandService brandService, SparePartService sparePartService, InvoiceService invoiceService,
                    InvoiceDao invoiceDao, QuarterYearService quarterYearService, FacturationService facturationService,
                    ProjectInfoProperties projectInfoProperties, RepairItemService repairItemService, MailQueueService mailQueueService, InvoicePDFService invoicePDFService,
                    PrinterServiceFacade printerServiceFacade, ServiceRecordService serviceRecordService, InvoiceNumberGenerator invoiceNumberGenerator, PDFGenerator pdfGenerator) {
    this.customerService = customerService;
    this.printerService = printerService;
    this.modelService = modelService;
    this.brandService = brandService;
    this.sparePartService = sparePartService;
    this.invoiceService = invoiceService;
    this.quarterYearService = quarterYearService;

    this.facturationService = facturationService;
    this.repairItemService = repairItemService;
    this.mailQueueService = mailQueueService;
    this.invoicePDFService = invoicePDFService;
    this.printerServiceFacade = printerServiceFacade;
    this.serviceRecordService = serviceRecordService;
      this.invoiceNumberGenerator = invoiceNumberGenerator;
      this.pdfGenerator = pdfGenerator;
  }

  /**
   * @param args
   * @throws Exception
   */
  @Override
  @Transactional
  public void run(String... args) throws Exception {

    try {
      Customer companySNMP = new Customer();
      companySNMP.setCompanyName("JONAS s.r.o");
      companySNMP.setIco("ICO" + 12345678);
      companySNMP.setDic("CZ" + (123456666));
      companySNMP.setEmail("jonassanislo2@gmail.com");
      companySNMP.setAddress(new Address("Krouzova 3016", "Praha", "14300", "CZ"));
      companySNMP.setPhoneNumber(new PhoneNumber("420", "778009067"));
      Printer printerSNMP = new Printer();
      printerSNMP.setIpAddress("10.20.0.134");
      printerSNMP.setIdentificationOfPrinter("Spodni sklep");
      printerSNMP.setSerialNumber("MC1000001");
      printerSNMP.setRent_price(500);
      printerSNMP.setCURRENTNumOfBWCopy(1000);
      printerSNMP.setCURRENTNumOfColorCopy(1000);


      customerService.save(companySNMP);
      printerService.save(printerSNMP);

      customerService.assignPrinterToCustomer(companySNMP.getId(), printerSNMP.getId());


      DataGenerator DG = new DataGenerator();
      Random random = new Random();
      // ******************************* BRAND *************************************************
      List<Brand> brands = DG.generateBrands();
      brands.forEach(brandService::save);

      // ******************************* PRINTER + MODEL *************************************************
      List<PrinterModel> MinoltaPrinterModels = DG.generatePrinterModels(brands.get(0));
      MinoltaPrinterModels.forEach(modelService::save);

        List<PrinterModel> printerModels = new ArrayList<>(MinoltaPrinterModels);

      List<Printer> printers = DG.generatePrinters(printerModels);
      printers.forEach(printerService::save);

    /*
    // ******************************* SPARE PART + MODEL *************************************************

    List<SparePartModel> CanonSparePartsModels = DG.generateSparePartModels(brands.get(0));
    CanonSparePartsModels.forEach(modelService::save);

    List<SparePartModel> HPSparePartsModels = DG.generateSparePartModels(brands.get(1));
    HPSparePartsModels.forEach(modelService::save);

    List<SparePartModel> MinoltaSparePartsModels = DG.generateSparePartModels(brands.get(2));
    MinoltaSparePartsModels.forEach(modelService::save);

    List<SparePartModel> sparePartModels = new ArrayList<>();
    sparePartModels.addAll(CanonSparePartsModels);
    sparePartModels.addAll(HPSparePartsModels);
    sparePartModels.addAll(MinoltaSparePartsModels);

    List<SparePart> spareParts = DG.generateSpareParts(sparePartModels);
    spareParts.forEach(sparePartService::save);
    // ******************************* ASSIGN SPARE PARTS TO PRINTER MODELS *************************************************
    Collections.shuffle(sparePartModels);
    for (PrinterModel printerModel : printerModels) {
      for (int i = 0; i < 8; i++) {
        SparePartModel sparePartModel = sparePartModels.get(random.nextInt(0, sparePartModels.size()));
        printerModel.addSparePartModel(sparePartModel);
        sparePartModel.addPrinterModel(printerModel);
        modelService.update(sparePartModel);
      }
      modelService.update(printerModel);
    }
    // ******************************* CUSTOMER *************************************************
    */
//      CUSTOMERS
      List<Customer> customers = DG.getRealCustomers();
      customers.forEach(customerService::save);

      try {
        for (int i = 0; i < 2; i++) {
          Customer customer = customers.get(i);
          List<Invoice> invoices = invoiceService.findInvoicesByCustomerId(customer.getId());
          invoices.get(0).setQuarterYear(quarterYearService.getNextQuarterYear(quarterYearService.getCurrentQuarterYear()));
        }
      }catch (Exception e) {
        e.printStackTrace();
      }


      // ******************************* ASSIGN PRINTER TO CUSTOMER *************************************************
      int customerIndex = 0;
      for (Printer printer : printers) {
        Customer actual = customers.get(customerIndex % customers.size());
        customerService.assignPrinterToCustomer(actual.getId(), printer.getId());
        customerIndex++;
      }
      // ******************************* SETTING COUNTS FOR PRINTER *************************************************
      printers.forEach(printer -> {
        try {
          printer.setCyanTonerLevel(random.nextInt(10, 100));
          printer.setMagentaTonerLevel(random.nextInt(10, 100));
          printer.setYellowTonerLevel(random.nextInt(10, 100));
          printer.setBlackTonerLevel(random.nextInt(10, 100));
          printerService.update(printer);
          printerService.setCurrentNumOfBwCopy(printer.getId(),
                  printer.getCURRENTNumOfBWCopy() + random.nextInt(0, 2000));
          printerService.setCurrentNumOfColorCopy(printer.getId(),
                  printer.getCURRENTNumOfColorCopy() + random.nextInt(0, 1000));
        } catch (Exception e) {
          logger.warn(e.getMessage());
        }
      });
    /*
    // ******************************* Create Repairment and add Repairment *************************************************

    Printer myPrinter1 = printers.get(0);
    Printer myPrinter2 = printers.get(1);
    List<SparePart> spareParts1 = spareParts.subList(0, 5);
    List<SparePart> spareParts2 = spareParts.subList(5, 10);
    List<SparePart> spareParts3 = spareParts.subList(10, 15);

  try {

      // ******************************* Create two Repairments *************************************************

      List<RepairItem> repairItems = spareParts1.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 1, 200))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter1.getId(), "Printer 1 Description 1.0", 1000,
          repairItems);

      List<RepairItem> repairItems2 = spareParts2.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 1, 100))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter1.getId(), "Printer 1 Description 1.2", 2000,
          repairItems2);

      // ******************************* Change Repair Items *************************************************
      for (RepairItem repairItem : repairItems) {
        try {
          repairItemService.setAmount(repairItem, 5);
          // serviceRecordService.calculateTotalPrice(serviceRecordService.findActualServiceRecordForPrinter(myPrinter1));
        } catch (IllegalArgumentException e) {
          logger.warn("Validation failed during amount update: {}", e.getMessage());
        }
      }
      // ******************************* Create Repairments other Printer *************************************************
      List<RepairItem> repairItems3 = spareParts3.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 10, 500))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter2.getId(), "Printer 2 Description 1.0", 999,
          repairItems3);

    } catch (Exception e) {
      logger.warn(e.getMessage());
    }*/

      // ******************************* CLOSING INVOICES BY QUARTER YEAR*************************************************
//      try {
//        QuarterYear quarterYear = quarterYearService.getCurrentQuarterYear();
//        System.out.println(quarterYear);
//        List<Invoice> invoices = invoiceService.findInvoicesByQuarterYearId(quarterYear.getId());
//        System.out.println("Invoice size: " + invoices.size() + "\n");
//        invoices.forEach(invoice -> {
//          try {
//            System.out.println("calculateInvoicePrinters " + invoice.getCustomer().getName());
//            facturationService.calculateInvoicePrinters(invoice.getId());
//            System.out.println("closeInvoiceAndResetPrinters");
//            facturationService.closeInvoiceAndResetPrinters(invoice.getId());
//          } catch (Exception e) {
//            logger.error(e.getMessage());
//          }
//        });
//      } catch (Exception e) {
//        logger.warn(e.getMessage());
//      }

      // ******************************* INCREMENT COUNTS FOR PRINTER 2 *************************************************
      printerService.findAll().forEach(printer -> {
        try {
          printer.setCyanTonerLevel(random.nextInt(10, 100));
          printer.setMagentaTonerLevel(random.nextInt(10, 100));
          printer.setYellowTonerLevel(random.nextInt(10, 100));
          printer.setBlackTonerLevel(random.nextInt(10, 100));
          printerService.update(printer);
          printerService.setCurrentNumOfBwCopy(printer.getId(),
                  printer.getCURRENTNumOfBWCopy() + random.nextInt(1, 200));
          printerService.setCurrentNumOfColorCopy(printer.getId(),
                  printer.getCURRENTNumOfColorCopy() + random.nextInt(1, 100));
        } catch (Exception e) {
          logger.warn(e.getMessage());
        }
      });


      // ******************************* Create NEW REPAIRMENTS *************************************************
/*    Printer myPrinter3 = printers.get(2);
    try {
      List<RepairItem> repairItems = spareParts1.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 1, 100))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter1.getId(), "Printer 1 Description 2.0", 1000,
          repairItems);
      List<RepairItem> repairItems2 = spareParts2.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 2, 200))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter2.getId(), "Printer 2 Description 2.0", 2000,
          repairItems2);
      List<RepairItem> repairItems3 = spareParts3.stream()
          .map(sp -> repairItemService.CreateRepairItem(sp.getId(), 1, 1000))
          .toList();
      printerServiceFacade.createRepairmentForPrinter(myPrinter3.getId(), "Printer 3 Description 2.0", 3000,
          repairItems3);

    } catch (Exception e) {
      logger.warn(e.getMessage());
    }*/
      // ******************************* CLOSING INVOICES BY NEXT QUARTER YEAR*************************************************
  /*  try {
      QuarterYear quarterYear = quarterYearService.getCurrentQuarterYear();
      QuarterYear next = quarterYearService.getNextQuarterYear(quarterYear);
      System.out.println(next);
      List<Invoice> invoices = invoiceService.findInvoicesByQuarterYearId(next.getId());
      System.out.println("Invoice size: " + invoices.size() + "\n");
      invoices.forEach(invoice -> {
        try {
          System.out.println("calculateInvoicePrinters");
          facturationService.calculateInvoicePrinters(invoice.getId());
          System.out.println("closeInvoiceAndResetPrinters");
          facturationService.closeInvoiceAndResetPrinters(invoice.getId());
        } catch (Exception e) {
          logger.error(e.getMessage());
        }
      });
    } catch (Exception e) {
      logger.warn(e.getMessage());
    }
*/


      // ******************************* GENERATE QUARTER TEST *************************************************
/*
    try {
      System.out.println("Generating quarteryears");
      QuarterYear quarterYear = quarterYearService.getCurrentQuarterYear();
      QuarterYear next = quarterYearService.getNextQuarterYear(quarterYear);
      for (int i = 0; i < 10; i++) {
        System.out.println(next);
        next = quarterYearService.getNextQuarterYear(next);
      }
      System.out.println(next);
    } catch (Exception e) {
      e.printStackTrace();
      throw new RuntimeException(e);
    }*/

      // ******************************* CLOSING INVOICES MULTI YEAR TEST*************************************************
/*        QuarterYear quarterYear = quarterYearService.getCurrentQuarterYear();
        QuarterYear next = quarterYearService.getNextQuarterYear(quarterYear);
        QuarterYear nextNext;

        System.out.println("************************* CLOSING MULTIPLE QUARTER YEAR **************************");
        for (int i = 0; i < 10

                ; i++) {
          nextNext = quarterYearService.getNextQuarterYear(next);
          System.out.println(nextNext);
          List<Invoice> invoices = invoiceService.findInvoicesByQuarterYearId(nextNext.getId());
          System.out.println("Invoice size: " + invoices.size() + "\n");
          invoices.forEach(invoice -> {
            try {
              System.out.println("calculateInvoicePrinters");
              facturationService.calculateInvoicePrinters(invoice.getId());
              System.out.println("closeInvoiceAndResetPrinters");
              facturationService.closeInvoiceAndResetPrinters(invoice.getId());
            } catch (Exception e) {
              logger.error(e.getMessage());
            }
          });
          next = nextNext;
        }*/


//     ******************************* INVOICES PDF GEN  *************************************************

/*      try {
        QuarterYear quarterYear = quarterYearService.getCurrentQuarterYear();
        List<Invoice> invoices = invoiceService.findInvoicesByQuarterYearId(quarterYear.getId());
        invoices.forEach(pdfGenerator::generatePDF);

        System.out.println("Invoices saved to disk");
        System.out.println("Sending ");

        mailQueueService.sendInvoiceToMailQueue(invoices);
      } catch (Exception e) {
        logger.warn(e.getMessage());
      }*/


//        Invoice invoice = invoiceService.findInvoicesByCustomerId(companySNMP.getId()).get(0);
//        facturationService.calculateInvoicePrinters(invoice.getId());
//        facturationService.closeInvoiceResetPrintersGeneratePDF(invoice.getId());
//        mailQueueService.sendInvoiceToMailQueue(invoice);


    }catch (Exception e) {
      logger.error(e.getMessage());
    }



    System.out.println("LOADING HAS FINISHED");

  }
}
