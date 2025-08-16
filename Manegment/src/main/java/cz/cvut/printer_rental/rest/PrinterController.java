package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.PrinterDTO;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.service.PrinterService;
import cz.cvut.printer_rental.dto.request.SetCopiesRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/printers")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class PrinterController {
  private static final Logger logger = LoggerFactory.getLogger(PrinterController.class);

  private final PrinterService printerService;

  @Autowired
  public PrinterController(PrinterService printerService) {
    this.printerService = printerService;
  }

  /**
   * Retrieves a list of all printers available in the system.
   *
   * @return a {@link ResponseEntity} containing a list of {@link PrinterDTO} and an HTTP status:
   *         - 200 OK if printers are found.
   *         - 404 NOT FOUND if no printers are available.
   */
  // Get all printers
  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<PrinterDTO>> getAllPrinters() {
    List<Printer> printers = printerService.findAll();
    if (printers.isEmpty()) {
      logger.warn("No printers found");
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    List<PrinterDTO> dtos = printerService.findAll().stream().map(PrinterDTO::new).toList();
    return ResponseEntity.ok(dtos);
  }

  /**
   * Retrieves a printer by its unique identifier.
   *
   * @param id the unique identifier of the printer to retrieve
   * @return a {@link ResponseEntity} containing the {@link Printer} if found,
   *         or a {@link HttpStatus#NOT_FOUND} response if the printer does not exist
   */
  // Get printer by ID
  @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Printer> getPrinter(@PathVariable Integer id) {
    Printer printer = printerService.findById(id);
    if (printer == null) {
      logger.warn("Printer not found with id {}", id);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return ResponseEntity.ok(printer);
  }


  /**
   * Retrieves a list of printers associated with a specific customer identified by the provided customer ID.
   *
   * @param customerId The ID of the customer whose printers are to be retrieved.
   * @return A ResponseEntity containing a list of PrinterDTO objects representing the retrieved printers
   *         if found, or an HTTP status of NOT_FOUND if no printers are associated with the given customer ID.
   */
  @GetMapping(value = "/customer/{customerId}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<PrinterDTO>> getPrinterByCustomerId(@PathVariable Integer customerId) {
    List<Printer> printers = printerService.findByCustomer(customerId);

    if (printers.isEmpty()) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    List<PrinterDTO> dtos = printers.stream()
            .map(PrinterDTO::new)
            .collect(Collectors.toList());

    return ResponseEntity.ok(dtos);
  }

  /**
   * Creates a new printer resource.
   *
   * @param printer The printer object to be created. It should contain all the necessary details.
   * @return A {@link ResponseEntity} containing the created {@link Printer} object and the HTTP status code {@code 201 Created}.
   */
  // Create a new printer
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Printer> createPrinter(@RequestBody Printer printer) {
    printerService.save(printer);
    logger.debug("Printer created: {}", printer);
    return new ResponseEntity<>(printer, HttpStatus.CREATED);
  }

  /**
   * Updates an existing printer with the provided details.
   *
   * @param id the unique identifier of the printer to update
   * @param printer the updated printer details
   * @return a {@link ResponseEntity} containing the updated printer and an HTTP status of OK
   */
  // Update an existing printer
  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Printer> updatePrinter(@PathVariable Integer id, @RequestBody Printer printer) {
    printer.setId(id);
    printerService.update(printer);
    logger.debug("Printer updated: {}", printer);
    return new ResponseEntity<>(printer, HttpStatus.OK);
  }

  /**
   * Deletes a printer resource identified by its ID.
   *
   * @param id the unique identifier of the printer to be deleted
   * @return a {@link ResponseEntity} with HTTP status 204 (No Content)
   *         if the printer is successfully deleted
   */
  // Delete a printer
  @DeleteMapping(path = "/{id}")
  public ResponseEntity<Void> deletePrinter(@PathVariable Integer id) {
    printerService.deleteById(id);
    logger.debug("Printer deleted with id: {}", id);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }

  /**
   * Updates the current number of black-and-white (BW) copies for the specified printer.
   *
   * @param id      the unique identifier of the printer whose BW copy count is to be updated
   * @param request the request object containing the new number of BW copies
   * @return a ResponseEntity with an HTTP status of OK if the operation was successful
   */
  // Custom
  // Set current number of BW copies
  @PutMapping(value = "/{id}/set-bw-copies", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> setCurrentNumOfBwCopy(@PathVariable Integer id, @RequestBody SetCopiesRequest request) {
    printerService.setCurrentNumOfBwCopy(id, request.getAmount());
    return new ResponseEntity<>(HttpStatus.OK);
  }

  /**
   * Sets the current number of color copies for a printer identified by its ID.
   *
   * @param id the unique identifier of the printer for which the number of color copies is to be updated
   * @param request the request object containing the new number of color copies to be set
   * @return a {@link ResponseEntity} with HTTP status {@code OK} if the operation is successful
   */
  // Set current number of color copies
  @PutMapping(value = "/{id}/set-color-copies", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> setCurrentNumOfColorCopy(@PathVariable Integer id,
      @RequestBody SetCopiesRequest request) {
    printerService.setCurrentNumOfColorCopy(id, request.getAmount());
    return new ResponseEntity<>(HttpStatus.OK);
  }

}