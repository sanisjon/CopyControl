package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.RepairmentRequest;
import cz.cvut.printer_rental.service.PrinterServiceFacade;
import cz.cvut.printer_rental.service.RepairItemService;
import cz.cvut.printer_rental.model.RepairItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController()
@RequestMapping("/service")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class ServiceController {
  private final PrinterServiceFacade printerServiceFacade;
  private final RepairItemService repairItemService;

  @Autowired
  public ServiceController(PrinterServiceFacade printerServiceFacade, RepairItemService repairItemService) {
    this.printerServiceFacade = printerServiceFacade;
    this.repairItemService = repairItemService;
  }

  /**
   * Creates a new repairment for a printer based on the provided repairment request.
   * The method generates repair items, processes the repairment using the printer service facade,
   * and returns an HTTP response indicating the creation status.
   *
   * @param repairmentRequest the {@link RepairmentRequest} containing the details of the
   *                          printer, repair description, work price, and associated repair items
   * @return a {@link ResponseEntity} with an HTTP status of {@code CREATED} if the repairment was successfully created
   */
  @PostMapping(path = "/repairment")
  public ResponseEntity<Void> createRepairment(@RequestBody RepairmentRequest repairmentRequest) {
    List<RepairItem> repairItems = repairmentRequest.getRepairItems().stream()
        .map(item -> repairItemService.CreateRepairItem(item.getSparePartId(), item.getAmount(), item.getPrice()))
        .toList();

    printerServiceFacade.createRepairmentForPrinter(
        repairmentRequest.getPrinterId(),
        repairmentRequest.getDescription(),
        repairmentRequest.getWorkPrice(),
        repairItems);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

}
