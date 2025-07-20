package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.RepairmentDao;
import cz.cvut.printer_rental.model.RepairItem;
import cz.cvut.printer_rental.model.Repairment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepairmentService extends AbstractCrudService<Repairment> {
  private static final Logger logger = LoggerFactory.getLogger(RepairmentService.class);
  private final RepairmentDao repairmentDao;
  private final RepairItemService repairItemService;

  @Autowired
  public RepairmentService(RepairmentDao dao, RepairItemService repairItemService) {
    this.repairmentDao = dao;
    this.repairItemService = repairItemService;
  }

  @Override
  protected BaseDao<Repairment> selfDao() {
    return repairmentDao;
  }

  /**
   * Persists the given Repairment entity to the database.
   * If an exception occurs during the save operation,
   * it is logged and re-thrown.
   *
   * @param entity the Repairment entity to be saved
   * @throws RuntimeException if an exception occurs during the save operation
   */
  @Override
  public void save(Repairment entity) {
    try {
      super.save(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Retrieves a repairment by its unique identifier.
   *
   * @param id the unique identifier of the repairment to retrieve.
   * @return the {@link Repairment} object corresponding to the provided ID,
   *         or {@code null} if an error occurs or the entity is not found.
   */
  @Override
  public Repairment findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves all Repairment entities from the database.
   *
   * @return a list of all Repairment entities; if an error occurs during
   *         retrieval, null is returned.
   */
  @Override
  public List<Repairment> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Updates the specified {@link Repairment} entity.
   * If an error occurs during the operation, it is logged and rethrown.
   *
   * @param entity the {@link Repairment} entity to be updated
   * @throws RuntimeException if an exception occurs during the update operation
   */
  @Override
  public void update(Repairment entity) {
    try {
      super.update(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Deletes the specified {@link Repairment} entity from the data store.
   * Logs any encountered exceptions and rethrows them for higher-level handling.
   *
   * @param entity the {@link Repairment} entity to be deleted
   */
  @Override
  public void delete(Repairment entity) {
    try {
      super.delete(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Creates a new repairment instance with the specified repair items, description, and work price.
   *
   * @param repairItems the list of repair items associated with the repairment
   * @param description a brief description of the repairment
   * @param work_price the cost of the work associated with the repairment
   * @return the created {@link Repairment} instance with the provided attributes
   */
  /* NON PERSISTENCE */
  @Transactional
  public Repairment CreateRepairment(List<RepairItem> repairItems, String description, double work_price) {
    Repairment repairment = new Repairment();
    repairment.setDescription(description);
    repairment.setRepairItems(repairItems);
    repairment.setWorkPrice(work_price);
    // super.save(repairment);
    return repairment;

  }

  /**
   * Calculates the total price of a repairment based on its repair items and work price.
   * The calculated total price is then updated on the repairment object and persisted in the database.
   *
   * @param repairment the repairment object for which the total price is calculated; it contains
   *                   information about repair items and work price
   */
  @Transactional
  public void CalculatePrice(Repairment repairment) {
    double sum = 0.0;

    if (repairment.getRepairItems() != null && !repairment.getRepairItems().isEmpty()) {
      sum = repairment.getRepairItems().stream()
          .mapToDouble(repairItem -> repairItem.getAmount() * repairItem.getPrice_per_unit())
          .sum();
    }
    sum += repairment.getWorkPrice();

    repairment.setTotalPrice(sum);
    repairmentDao.update(repairment);
  }

}
