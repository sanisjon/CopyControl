package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.CustomerDao;
import cz.cvut.printer_rental.dao.PrinterDao;
import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.exception.InvalidInputException;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.model.PrinterModel;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PrinterService extends AbstractCrudService<Printer> {
  private static final Logger logger = LoggerFactory.getLogger(PrinterService.class);

  private final PrinterDao printerDao;
  private final CustomerDao customerDao;

  private final ModelService modelService;

  @Autowired
  public PrinterService(PrinterDao printerDao, CustomerDao customerDao, ModelService modelService) {
    this.customerDao = customerDao;
    this.printerDao = printerDao;
    this.modelService = modelService;
  }

  @Override
  protected BaseDao<Printer> selfDao() {
    return printerDao;
  }

  /**
   * Saves the given Printer entity to the database. Ensures that the entity is
   * not null and checks for duplicate entries before proceeding with the save
   * operation.
   *
   * @param entity the Printer object to be saved, must not be null
   * @throws NullPointerException if the provided Printer entity is null
   * @throws DuplicateEntityException if a duplicate Printer entity is detected
   */
  @Override
  @Transactional
  public void save(Printer entity) {
    Objects.requireNonNull(entity, "Printer cannot be null");
    checkForDuplicates(entity);
    super.save(entity);
  }

  /**
   * Updates the given Printer entity in the database. If the entity already exists,
   * the existing record is updated with the provided values. If it does not exist,
   * it delegates to the superclass update method.
   *
   * @param entity the Printer entity to update; must not be null
   * @throws NullPointerException if the entity parameter is null
   */
  @Override
  @Transactional
  public void update(Printer entity) {
    Objects.requireNonNull(entity, "Printer cannot be null");
    checkForDuplicates(entity);
    if (printerDao.exists(entity.getId())) {
      Printer existing = printerDao.find(entity.getId());
      existing.copyFrom(entity);
      printerDao.update(existing);
      return;
    }
    super.update(entity);
  }

  /**
   * Deletes the printer entity associated with the specified ID.
   *
   * @param id the unique identifier of the printer entity to be deleted
   */
  @Transactional
  public void deleteById(Integer id) {
    Printer printer = printerDao.find(id);
    delete(printer);
  }

  /**
   * Retrieves a list of printers associated with the specified customer.
   *
   * @param customerId the ID of the customer whose printers are to be retrieved.
   * @return a list of printers associated with the given customer, or {@code null} if the customer is not found.
   */
  @Transactional
  public List<Printer> findByCustomer(Integer customerId) {
    Customer customer = customerDao.find(customerId);
    if (customer == null) {
      logger.error("Customer with ID {} not found", customerId);
      return null;
    }
    return printerDao.findByCustomer(customer);
  }

  /**
   * Finds and retrieves a list of printers associated with the given model ID.
   *
   * @param modelId the ID of the printer model to search for
   * @return a list of printers associated with the specified model, or {@code null} if the model does not exist
   */
  @Transactional
  public List<Printer> findPrintersByModel(Integer modelId) {
    PrinterModel model = modelService.getPrinterModelByID(modelId);
    if (model == null) {
      logger.error("Model with ID {} not found", modelId);
      return null;
    }
    return printerDao.findByModel(model);
  }

  /**
   * Retrieves a list of printers that are not associated with any customer.
   * This method interacts with the underlying data access layer to fetch
   * printers marked as free or unassigned.
   *
   * @return a list of {@code Printer} objects that are not assigned to any customer.
   */
  @Transactional
  public List<Printer> findPrintersWithNoCustomer() {
    return printerDao.findFree();
  }

  /**
   * Assigns a customer to a printer and updates the printer information in the database.
   * This method ensures that the provided customer and printer objects are not null,
   * associates the customer with the printer, updates the printer in the database,
   * and logs the assignment operation.
   *
   * @param customer the customer to be assigned to the printer; must not be null
   * @param printer the printer to which the customer is assigned; must not be null
   */
  @Transactional
  public void assignCustomerToPrinter(Customer customer, Printer printer) {
    Objects.requireNonNull(customer);
    Objects.requireNonNull(printer);
    printer.setCustomer(customer);
    printerDao.update(printer);
    logger.debug("Successfully assigned customer {} to printer {}", customer.getId(), printer.getId());
  }

  /**
   * Unassigns the customer from the specified printer by setting its customer to null and updating the printer in the database.
   *
   * @param printer the printer object from which the assigned customer will be removed
   */
  @Transactional
  public void unassignCustomerFromPrinter(Printer printer) {
    printer.setCustomer(null);
    printerDao.update(printer);
  }

/**
 * Updates the printer's black-and-white and color copy counts to match its current counts.
 *
 * This method retrieves the current number of black-and-white and color copies
 * from the given printer object and updates its respective fields accordingly.
 * The updated data is then saved to the database.
 *
 * @param printer the printer object whose copy counts are to be updated.
 *                Must not be null.
 * @throws NullPointerException if the provided printer object is null.
 */
/*Tato funkce srovná hodnotu posledního zápistu s aktuaálním stavem počítadel*/
  @Transactional
  public void establishCounts(Printer printer) {
    Objects.requireNonNull(printer);
    printer.setNumOfBWCopy(printer.getCURRENTNumOfBWCopy());
    printer.setNumOfColorCopy(printer.getCURRENTNumOfColorCopy());
    printerDao.update(printer);
  }

  /**
   * Updates the current number of black-and-white copies for a printer, if the provided
   * amount is not less than the current value stored in the system. If the amount is less
   * than the current value, an {@code InvalidInputException} is thrown.
   *
   * @param printerId the unique identifier of the printer being updated
   * @param amount the new amount of black-and-white copies to be set for the printer
   * @throws InvalidInputException if the new amount is less than the printer's current number of black-and-white copies
   */
  @Transactional
  public void setCurrentNumOfBwCopy(Integer printerId, Integer amount) {
    Printer printer = printerDao.find(printerId);
    if (printer.getNumOfBWCopy() <= amount) {
      printer.setCURRENTNumOfBWCopy(amount);
      printerDao.update(printer);
    } else {
      logger.warn("Invalid input current amount of BWCopy {} is higher than amount {}",
          printer.getCURRENTNumOfBWCopy(), amount);
      throw new InvalidInputException(
          String.format("Invalid input: current amount %d is higher than amount %d",
              printer.getCURRENTNumOfBWCopy(), amount));
    }
  }

  /**
   * Updates the current number of color copies for a specified printer if the new amount
   * is equal to or greater than the existing value. Throws an exception if the new amount
   * is less than the current number.
   *
   * @param printerId the unique identifier of the printer to be updated
   * @param amount the new number of color copies to be set
   */
  @Transactional
  public void setCurrentNumOfColorCopy(Integer printerId, Integer amount) {
    Printer printer = printerDao.find(printerId);
    if (printer.getNumOfColorCopy() <= amount) {
      printer.setCURRENTNumOfColorCopy(amount);
      printerDao.update(printer);
    } else {
      logger.warn("Invalid input current amount of ColorCopy {} is higher than amount {}",
          printer.getCURRENTNumOfColorCopy(), amount);
      throw new InvalidInputException(
          String.format("Invalid input: current amount %d is higher than amount %d",
              printer.getCURRENTNumOfColorCopy(), amount));
    }
  }

  /**
   * Checks for duplicate printers based on their serial number.
   * Throws a {@code DuplicatePropertyException} if a printer with the same
   * serial number but a different ID already exists in the system.
   *
   * @param entity the printer entity to check for duplicates; must not be null
   * @throws NullPointerException if the provided entity is null
   * @throws DuplicatePropertyException if a duplicate printer with the same serial number exists
   */
  private void checkForDuplicates(Printer entity) {
    Objects.requireNonNull(entity);
    Printer existingPrinter = printerDao.findBySerialNumber(entity.getSerialNumber());
    if (existingPrinter != null && !existingPrinter.getId().equals(entity.getId())) {
      throw new DuplicatePropertyException(
          "Printer with serial number " + entity.getSerialNumber() + " already exists.");
    }
  }
}
