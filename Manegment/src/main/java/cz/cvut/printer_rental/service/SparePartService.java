package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.SparePartDao;
import cz.cvut.printer_rental.model.*;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class SparePartService extends AbstractCrudService<SparePart> {
  private static final Logger logger = LoggerFactory.getLogger(SparePartService.class);
  private final SparePartDao sparePartDao;
  private final ModelService modelService;
  private final PrinterService printerService;

  @Autowired
  public SparePartService(SparePartDao sparePartDao, ModelService modelService, PrinterService printerService) {
    this.sparePartDao = sparePartDao;
    this.modelService = modelService;
    this.printerService = printerService;
  }

  @Override
  protected BaseDao<SparePart> selfDao() {
    return sparePartDao;
  }

  /**
   * Saves the given SparePart entity to the database. This method is transactional
   * and ensures that the operation is completed successfully or rolled back in
   * case of an error.
   *
   * @param entity the SparePart entity to be saved
   */
  @Override
  @Transactional
  public void save(SparePart entity) {
    try {
      super.save(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Finds and returns a SparePart object by its unique identifier.
   *
   * @param id the unique identifier of the SparePart to be retrieved.
   * @return the SparePart object if found; otherwise, returns null in case of exceptions or if no SparePart is found.
   */
  @Override
  @Transactional
  public SparePart findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves all spare parts available in the database.
   *
   * @return a list of {@code SparePart} objects, or {@code null} if an exception occurs.
   */
  @Override
  @Transactional
  public List<SparePart> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Updates the provided SparePart entity in the system.
   * Executes within a transactional context to ensure data consistency.
   * Logs any exceptions encountered during the update process and rethrows them for further handling.
   *
   * @param entity the SparePart entity to be updated in the system.
   * @throws Exception if an error occurs during the update operation.
   */
  @Override
  @Transactional
  public void update(SparePart entity) {
    try {
      super.update(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Deletes the provided SparePart entity from the repository.
   *
   * @param entity the SparePart object to be deleted
   * @throws Exception if an error occurs during deletion
   */
  @Override
  @Transactional
  public void delete(SparePart entity) {
    try {
      super.delete(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Retrieves a list of spare parts associated with the given model ID.
   *
   * @param modelId the ID of the spare part model for which spare parts need to be found
   * @return a list of {@code SparePart} objects corresponding to the provided model ID,
   *         or {@code null} if an error occurs
   */
  @Transactional
  public List<SparePart> findSparePartsByModel(Integer modelId) {
    try {
      SparePartModel model = modelService.getSparePartModelByID(modelId);
      return sparePartDao.findByModel(model);
    } catch (Exception e) {
      logger.error("Error occurred while finding spare parts by model ID: {}", modelId);
      return null; // Return null or handle as needed
    }
  }

  /**
   * Finds and retrieves a list of spare parts compatible with a given printer model.
   *
   * @param modelId the unique identifier of the printer model for which spare parts are needed
   * @return a list of {@code SparePart} objects compatible with the specified printer model,
   *         or {@code null} if an error occurs during retrieval
   */
  @Transactional
  public List<SparePart> findSparePartsForPrinterModel(Integer modelId) {
    try {
      PrinterModel model = modelService.getPrinterModelByID(modelId);
      return sparePartDao.findCompatibleForPrinterModel(model);
    } catch (Exception e) {
      logger.error("Error occurred while finding spare parts for printer model ID: {}", modelId);
      return null;
    }
  }

  /**
   * Finds spare parts compatible with the specified printer by its ID.
   *
   * @param printerId the unique identifier of the printer for which spare parts need to be found
   * @return a list of spare parts compatible with the specified printer, or {@code null} if an error occurs
   */
  @Transactional
  public List<SparePart> findSparePartsForPrinter(Integer printerId) {
    try {
      Printer printer = printerService.findById(printerId);
      return findSparePartsForPrinterModel(printer.getPrinterModel().getId());
    } catch (Exception e) {
      logger.error("Error occurred while finding spare parts for printer ID: {}", printerId);
      return null;
    }
  }

  /**
   * Increases the amount of a specific spare part by the given value.
   *
   * @param amount the amount to be added to the existing spare part quantity. Must be a positive integer.
   * @param sparePartID the ID of the spare part whose quantity is to be increased. Must not be null.
   * @throws NullPointerException if the {@code sparePartID} is null.
   * @throws IllegalArgumentException if the {@code amount} is negative or the specified spare part cannot be found.
   */
  public void increaseAmount(int amount, Integer sparePartID) {
    Objects.requireNonNull(sparePartID);
    try {
      SparePart part = sparePartDao.find(sparePartID);
      part.increaseAmount(amount);
      sparePartDao.update(part);
    } catch (IllegalArgumentException e) {
      logger.warn(e.getMessage());
      throw e;
    }
  }

  /**
   * Decreases the amount of a specific spare part by the specified value.
   *
   * @param amount The quantity to decrease from the spare part's current amount. Must be a positive integer.
   * @param sparePartID The unique identifier of the spare part whose amount is to be decreased. Must not be null.
   * @throws IllegalArgumentException If the specified amount or spare part ID is invalid.
   * @throws NullPointerException If the spare part ID is null.
   * @throws Exception If an error occurs during the database operations.
   */
  public void decreaseAmount(int amount, Integer sparePartID) {
    Objects.requireNonNull(sparePartID);
    try {
      SparePart part = sparePartDao.find(sparePartID);
      part.decreaseAmount(amount);
      sparePartDao.update(part);
    } catch (IllegalArgumentException e) {
      logger.warn(e.getMessage());
      throw e;
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Sets the amount of a specific spare part and updates its state in the system.
   *
   * @param amount The new amount to be set for the given spare part.
   * @param sparePart The spare part object whose amount is to be updated.
   */
  @Transactional
  public void setAmount(int amount, SparePart sparePart) {
    try {
      sparePart.setAmount(amount);
      super.update(sparePart);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }
}
