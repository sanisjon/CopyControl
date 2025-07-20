package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.model.RepairItem;
import cz.cvut.printer_rental.model.Repairment;
import cz.cvut.printer_rental.model.ServiceRecord;
import jakarta.persistence.Access;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrinterServiceFacade {
  private static final Logger logger = LoggerFactory.getLogger(PrinterServiceFacade.class);
  private final PrinterService printerService;
  private final CustomerService customerService;
  private final InvoiceService invoiceService;
  private final ServiceRecordService serviceRecordService;
  private final RepairmentService repairmentService;
  private final RepairItemService repairItemService;

  @Autowired
  public PrinterServiceFacade(PrinterService printerService, CustomerService customerService,
      InvoiceService invoiceService, ServiceRecordService serviceRecordService, RepairmentService repairmentService,
      RepairItemService repairItemService) {
    this.printerService = printerService;
    this.customerService = customerService;
    this.invoiceService = invoiceService;
    this.serviceRecordService = serviceRecordService;
    this.repairmentService = repairmentService;
    this.repairItemService = repairItemService;
  }


  /**
   * Creates a repairment for a specific printer and associates it with the current
   * service record. If the printer does not have an existing valid service record
   * for the current time period, a new service record is created. The repairment,
   * along with the associated repair items, is added to the service record,
   * and the total price of the service record is recalculated.
   *
   * @param printerId   the unique identifier of the printer requiring repair
   * @param description a description of the repair work to be conducted
   * @param workPrice   the cost of the labor required for the repair
   * @param repairItems a list of repair items to be included in the repair
   */
  public void createRepairmentForPrinter(Integer printerId, String description, int workPrice,
      List<RepairItem> repairItems) {
    try {
      Printer printer = printerService.findById(printerId);
      ServiceRecord serviceRecord = null;
      // IF Service Record existing for this Printer in current Quarter Year related
      // to Customer actual Invoice
      if (serviceRecordService.doesPrinterHaveActualServiceRecord(printer)) {
        // FIND it
        serviceRecord = serviceRecordService.findActualServiceRecordForPrinter(printer);
      } else {
        // ELSE create one
        serviceRecord = serviceRecordService.createServiceRecordForPrinter(printer);
      }
      // CREATE and add Repairment with Repair Items and Calculate() total price
      Repairment repairment = repairmentService.CreateRepairment(repairItems, description, workPrice);
      serviceRecordService.addRepairmentToServiceRecord(repairment, serviceRecord);
      serviceRecordService.calculateTotalPrice(serviceRecord);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

}
