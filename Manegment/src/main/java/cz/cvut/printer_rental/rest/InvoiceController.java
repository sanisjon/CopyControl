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

  /**
   * Retrieves a list of invoices based on optional filter parameters.
   *
   * @param customerId    Optional parameter to filter invoices by a specific customer ID.
   *                      If provided, only invoices associated with this customer will be returned.
   * @param quarterYearId Optional parameter to filter invoices by a specific quarter-year ID.
   *                      If provided, only invoices associated with this quarter-year will be returned.
   * @param paid          Optional parameter to filter invoices based on payment status.
   *                      If true, only paid invoices will be returned. If false, only unpaid invoices
   *                      will be returned. If not provided, invoices with any payment status will be returned.
   * @return A {@code ResponseEntity} containing a list of {@code InvoiceDTO} objects matching the filters,
   *         or an empty list if no invoices are found.
   */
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

  /**
   * Retrieves an invoice by its unique identifier.
   *
   * @param id the unique identifier of the invoice to retrieve
   * @return a {@link ResponseEntity} containing the {@link InvoiceDTO} if found,
   *         or a {@link ResponseEntity} with {@link HttpStatus#NOT_FOUND} if the invoice does not exist
   */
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

  /**
   * Retrieves a list of invoices for a specified customer.
   *
   * @param customerId the unique identifier of the customer whose invoices are to be retrieved.
   * @return a {@code ResponseEntity} containing a list of {@code InvoiceDTO} objects
   *         representing the customer's invoices; if no invoices are found, returns
   *         {@code HttpStatus.NOT_FOUND}.
   */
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

  /**
   * Fetches a list of printer state copy details associated with the given invoice ID.
   *
   * @param invoiceId The ID of the invoice for which the printer state copies are to be retrieved.
   * @return A {@link ResponseEntity} containing a list of {@link PrinterStateCopyDTO} objects if found.
   *         Returns a {@link HttpStatus#NOT_FOUND} if the invoice is not found or an error occurs.
   */
  @GetMapping(value = "/copies/{invoiceId}", produces = MediaType.APPLICATION_JSON_VALUE)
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
  /**
   * Creates a new invoice and saves it to the system.
   *
   * @param invoice the invoice object to be created and saved
   * @return a {@link ResponseEntity} containing the created invoice object and HTTP status code 201 (Created)
   */
  // Create a new invoice
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Invoice> createInvoice(@RequestBody Invoice invoice) {
    invoiceService.save(invoice);
    logger.debug("Invoice created: {}", invoice);
    return new ResponseEntity<>(invoice, HttpStatus.CREATED);
  }
  /**
   * Updates an existing invoice with the provided details.
   *
   * @param id the unique identifier of the invoice to update
   * @param invoice the invoice object containing updated details
   * @return a ResponseEntity containing the updated invoice and an HTTP status code
   */
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Invoice> updateInvoice(@PathVariable Integer id, @RequestBody Invoice invoice) {
    invoice.setId(id);
    invoiceService.update(invoice);
    logger.debug("Invoice updated: {}", invoice);
    return new ResponseEntity<>(invoice, HttpStatus.OK);
  }

  /**
   * Deletes an invoice by its ID.
   *
   * @param id the ID of the invoice to be deleted.
   * @return a ResponseEntity with HTTP status NO_CONTENT if the deletion is successful.
   */
  // Delete an invoice
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping(path = "/{id}")
  public ResponseEntity<Void> deleteInvoice(@PathVariable Integer id) {
    invoiceService.deleteById(id);
    logger.debug("Invoice deleted with id: {}", id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}