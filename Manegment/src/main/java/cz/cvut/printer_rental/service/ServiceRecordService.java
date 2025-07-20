package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.*;
import cz.cvut.printer_rental.exception.AlreadyExistsException;
import cz.cvut.printer_rental.model.*;
import jakarta.persistence.Access;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ServiceRecordService extends AbstractCrudService<ServiceRecord> {
  private static final Logger logger = LoggerFactory.getLogger(ServiceRecordService.class);
  private final PrinterDao printerDao;
  private final InvoiceService invoiceService;
  private final ServiceRecordDao serviceRecordDao;
  private final RepairmentService repairmentService;

  @Autowired
  public ServiceRecordService(PrinterDao printerDao, InvoiceDao invoiceDao, InvoiceService invoiceService,
      ServiceRecordDao serviceRecordDao, RepairmentService repairmentService) {
    this.printerDao = printerDao;
    this.invoiceService = invoiceService;
    this.serviceRecordDao = serviceRecordDao;
    this.repairmentService = repairmentService;
  }

  @Override
  protected BaseDao<ServiceRecord> selfDao() {
    return serviceRecordDao;
  }

  /**
   * Saves the given ServiceRecord entity to the database.
   * This method overrides the save operation and ensures the process is wrapped
   * within a transactional context. If an error occurs during the save operation,
   * it logs the error message and propagates the exception.
   *
   * @param entity the ServiceRecord entity to be saved
   */
  @Override
  @Transactional
  public void save(ServiceRecord entity) {
    try {
      super.save(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Fetches a {@code ServiceRecord} entity by its unique identifier.
   *
   * @param id the unique identifier of the {@code ServiceRecord} to retrieve.
   * @return the {@code ServiceRecord} entity associated with the given ID,
   *         or {@code null} if no record is found or an error occurs.
   */
  @Override
  @Transactional
  public ServiceRecord findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves all the ServiceRecord entities from the database.
   * This method overrides the base class implementation to handle exceptions
   * and ensures that the process is transactional.
   *
   * @return a list of ServiceRecord objects, or null if an exception occurs.
   */
  @Override
  @Transactional
  public List<ServiceRecord> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Updates the provided {@code ServiceRecord} entity in the data source.
   * This method performs the update operation within a transactional context.
   * If an exception occurs during the update, it is logged and rethrown.
   *
   * @param entity the {@code ServiceRecord} entity to be updated
   * @throws Exception if an error occurs during the update process
   */
  @Override
  @Transactional
  public void update(ServiceRecord entity) {
    try {
      super.update(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Deletes the specified ServiceRecord entity from the database.
   *
   * @param entity the ServiceRecord entity to be deleted. Must not be null.
   * @throws Exception if an error occurs during the deletion process.
   */
  @Override
  @Transactional
  public void delete(ServiceRecord entity) {
    try {
      super.delete(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Creates a new {@link ServiceRecord} for the specified {@link Printer}.
   *
   * This method checks if the printer already has an active service record. If such a record exists,
   * it throws an {@link AlreadyExistsException}. Otherwise, it attempts to find an active invoice
   * for the given printer. If an invoice is present, a new service record is created and persisted.
   *
   * If no invoice is found or an error occurs during the process, the method logs the error and
   * returns {@code null}.
   *
   * @param printer the {@link Printer} object for which a new service record should be created.
   *                Must not be {@code null}.
   * @return the created {@link ServiceRecord} if successful, or {@code null} if an error occurs
   *         or an active invoice for the printer is not found.
   * @throws NullPointerException if the provided {@code printer} is {@code null}.
   * @throws AlreadyExistsException if an active service record already exists for the given printer.
   * @throws RuntimeException if no invoice is found for the given printer.
   */
  @Transactional
  public ServiceRecord createServiceRecordForPrinter(Printer printer) {
    Objects.requireNonNull(printer);
    try {
      if (doesPrinterHaveActualServiceRecord(printer)) {
        throw new AlreadyExistsException("Actual Service record for printer " + printer.getId() + " already exists");
      }
      Optional<Invoice> invoice = invoiceService.findActualInvoiceForPrinter(printer);
      if (invoice.isPresent()) {
        ServiceRecord serviceRecord = new ServiceRecord(printer, invoice.get());
        serviceRecordDao.persist(serviceRecord);
        return serviceRecord;
      } else {
        throw new RuntimeException("Invoice for printer" + printer.getId() + "not found");
      }
    } catch (Exception e) {
      logger.error("createServiceRecordForPrinter: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Adds a repairment to a given service record and updates the record in the database.
   *
   * @param repairment the repairment instance to be added to the service record; must not be null
   * @param serviceRecord the service record to which the repairment will be added; must not be null
   * @throws NullPointerException if either {@code repairment} or {@code serviceRecord} is null
   * @throws Exception if an error occurs while updating the service record in the database
   */
  @Transactional
  public void addRepairmentToServiceRecord(Repairment repairment, ServiceRecord serviceRecord) {
    Objects.requireNonNull(repairment);
    Objects.requireNonNull(serviceRecord);
    try {
      serviceRecord.addRepairment(repairment);
      serviceRecordDao.update(serviceRecord);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Calculates the total price for a given ServiceRecord by iterating through
   * its associated repairments and summing up their prices. Updates the
   * ServiceRecord with the calculated total price in the database.
   *
   * @param serviceRecord the ServiceRecord containing repairments whose prices
   *                      are to be calculated and summed to determine the
   *                      total price.
   * @throws Exception if an error occurs during price calculation or data update.
   */
  @Transactional
  public void calculateTotalPrice(ServiceRecord serviceRecord) {
    try {
      serviceRecord.getRepairments().forEach(repairmentService::CalculatePrice);
      serviceRecord.setTotalPrice(serviceRecord.getRepairments().stream().mapToDouble(Repairment::getTotalPrice).sum());
      serviceRecordDao.update(serviceRecord);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Finds the actual service record associated with a specified printer.
   *
   * This method retrieves the actual invoice for the given printer and, if an invoice
   * is found, searches for the corresponding service record linked to that invoice.
   * If no matching service record is found, an exception is thrown. In the event of
   * any error during execution, the method logs the error and returns {@code null}.
   *
   * @param printer the printer for which the service record is to be retrieved;
   *                must not be {@code null}.
   * @return the {@link ServiceRecord} associated with the specified printer
   *         in the actual invoice, or {@code null} if an error occurs.
   * @throws RuntimeException if no invoice is found for the printer or if no
   *                          service record is linked to the printer in the invoice.
   */
  @Transactional
  public ServiceRecord findActualServiceRecordForPrinter(Printer printer) {
    Objects.requireNonNull(printer, "Printer cannot be null");
    try {
      Optional<Invoice> actualInvoice = invoiceService.findActualInvoiceForPrinter(printer);

      if (actualInvoice.isPresent()) {
        return serviceRecordDao.findByInvoice(actualInvoice.get())
            .stream()
            .filter(serviceRecord -> serviceRecord.getPrinter().equals(printer))
            .findFirst()
            .orElseThrow(() -> new RuntimeException(
                "No Service Record found for printer " + printer.getId() + " in the actual invoice"));
      } else {
        throw new RuntimeException("Invoice for printer " + printer.getId() + " not found");
      }
    } catch (Exception e) {
      logger.error("findActualServiceRecordForPrinter: {}", e.getMessage());
      return null;
    }
  }

  /**
   * Determines whether the given printer has an associated actual service record.
   *
   * @param printer The printer for which the presence of an actual service record is to be verified.
   *                Must not be null.
   * @return {@code true} if the printer has an actual service record, {@code false} otherwise.
   * @throws NullPointerException if the given printer is null.
   * @throws RuntimeException if no invoice is found for the specified printer.
   */
  public boolean doesPrinterHaveActualServiceRecord(Printer printer) {
    Objects.requireNonNull(printer);
    Optional<Invoice> actualInvoice = invoiceService.findActualInvoiceForPrinter(printer);

    if (actualInvoice.isPresent()) {
      return serviceRecordDao.findByInvoice(actualInvoice.get())
          .stream()
          .anyMatch(serviceRecord -> serviceRecord.getPrinter()
              .equals(printer));
    } else {
      throw new RuntimeException("Invoice for printer " + printer.getId() + " not found");
    }
  }

}
