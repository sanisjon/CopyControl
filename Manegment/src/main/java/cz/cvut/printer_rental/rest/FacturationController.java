package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.service.FacturationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/facturations")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class FacturationController {
  private static final Logger logger = LoggerFactory.getLogger(FacturationController.class);

  private final FacturationService facturationService;

  @Autowired
  public FacturationController(FacturationService facturationService) {
    this.facturationService = facturationService;
  }

  /**
   * Calculates the printers associated with the specified invoice and updates its state.
   * This method triggers the business logic to process the printers for the invoice based on
   * the provided invoice ID, and updates the invoice in the database.
   *
   * @param id the ID of the invoice to process
   * @return a {@link ResponseEntity} with status {@code HttpStatus.OK} if the operation succeeds,
   *         or {@code HttpStatus.INTERNAL_SERVER_ERROR} if an error occurs
   */
  // Calculate invoice printers
  @PostMapping(value = "/calculate-printers/{id}")
  public ResponseEntity<Void> calculateInvoicePrinters(@PathVariable Integer id) {
    try {
      facturationService.calculateInvoicePrinters(id);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (IllegalAccessException e) {
      logger.error("Error calculating invoice printers for invoice id {}", id, e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  /**
   * Closes the specified invoice, marks it as closed, resets printer counts, and generates
   * a PDF representation of the invoice. Additionally, creates a new invoice for the customer
   * associated with the closed invoice and prepares it for the next quarter.
   *
   * @param id the unique identifier of the invoice to be closed
   * @return a {@code ResponseEntity} with status {@code HttpStatus.OK} if the operation is successful,
   *         or {@code HttpStatus.INTERNAL_SERVER_ERROR} if an error occurs
   */
  // Close invoice and reset printers
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping(value = "/close-and-reset-printers/{id}")
  public ResponseEntity<Void> closeInvoiceAndResetPrinters(@PathVariable Integer id) {
    try {
      facturationService.closeInvoiceResetPrintersGeneratePDF(id);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (Exception e) {
      logger.error("Error closing invoice and resetting printers for invoice id {}", id, e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}