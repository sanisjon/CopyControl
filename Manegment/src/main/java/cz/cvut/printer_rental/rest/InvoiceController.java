package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.InvoiceDTO;
import cz.cvut.printer_rental.dto.request.PrinterDTO;
import cz.cvut.printer_rental.dto.request.PrinterStateCopyDTO;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.service.InvoiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/invoices")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class InvoiceController {
  private static final Logger logger = LoggerFactory.getLogger(InvoiceController.class);

  private final InvoiceService invoiceService;

  @Autowired
  public InvoiceController(InvoiceService invoiceService) {
    this.invoiceService = invoiceService;
  }

  // Get all invoices
  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<InvoiceDTO>> getAllInvoices(
      @RequestParam(required = false) Integer customerId,
      @RequestParam(required = false) Integer quarterYearId,
      @RequestParam(required = false) Boolean paid) {

    List<Invoice> invoices;

    if (customerId != null) {
      invoices = invoiceService.findInvoicesByCustomerId(customerId);
    } else if (quarterYearId != null) {
      invoices = invoiceService.findInvoicesByQuarterYearId(quarterYearId);
    } else if (paid != null) {
      invoices = paid ? invoiceService.findPaidInvoices() : invoiceService.findUnpaidInvoices();
    } else {
      invoices = invoiceService.findAll();
    }

    if (invoices.isEmpty()) {
      logger.warn("No invoices found");
      return ResponseEntity.ok(Collections.emptyList());
    }
    List<InvoiceDTO> dtos = invoices.stream().map(InvoiceDTO::new).toList();
    return ResponseEntity.ok(dtos);
  }

  // Get invoice by ID
  @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<InvoiceDTO> getInvoice(@PathVariable Integer id) {
    Invoice invoice = invoiceService.findById(id);
    if (invoice == null) {
      logger.warn("Invoice not found with id {}", id);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    InvoiceDTO invoiceDTO = new InvoiceDTO(invoice);
    return ResponseEntity.ok(invoiceDTO);
  }

  @GetMapping(value = "/customer/{customerId}",produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<InvoiceDTO>> getCustomerInvoices(@PathVariable Integer customerId) {
    List<Invoice> invoices = invoiceService.findInvoicesByCustomerId(customerId);
    if (invoices.isEmpty()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    List<InvoiceDTO> dtos = invoices.stream()
            .map(InvoiceDTO::new)
            .collect(Collectors.toList());

    return ResponseEntity.ok(dtos);
  }

  @GetMapping(value = "/copies/{invoiceId}",produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<PrinterStateCopyDTO>> getPrinterStateCopiesForInvoiceByInvoiceId(@PathVariable Integer invoiceId){
    try {
      Invoice invoice = invoiceService.findById(invoiceId);
      Objects.requireNonNull(invoice);
      List<PrinterStateCopyDTO> dtos = invoice.getPrinterStateCopies().stream()
              .map(PrinterStateCopyDTO::new)
              .toList();
      return ResponseEntity.ok(dtos);
    }catch (Exception e) {
      logger.error(e.getMessage());
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
  // Create a new invoice
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Invoice> createInvoice(@RequestBody Invoice invoice) {
    invoiceService.save(invoice);
    logger.debug("Invoice created: {}", invoice);
    return new ResponseEntity<>(invoice, HttpStatus.CREATED);
  }
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Invoice> updateInvoice(@PathVariable Integer id, @RequestBody Invoice invoice) {
    invoice.setId(id);
    invoiceService.update(invoice);
    logger.debug("Invoice updated: {}", invoice);
    return new ResponseEntity<>(invoice, HttpStatus.OK);
  }

  // Delete an invoice
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping(path = "/{id}")
  public ResponseEntity<Void> deleteInvoice(@PathVariable Integer id) {
    invoiceService.deleteById(id);
    logger.debug("Invoice deleted with id: {}", id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}