package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.RepairItemDao;
import cz.cvut.printer_rental.model.RepairItem;
import cz.cvut.printer_rental.model.SparePart;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RepairItemService extends AbstractCrudService<RepairItem> {
  private static final Logger logger = LoggerFactory.getLogger(RepairItemService.class);
  private final RepairItemDao repairItemDao;
  private final SparePartService sparePartService;

  @Autowired
  public RepairItemService(RepairItemDao repairItemDao, SparePartService sparePartService) {
    this.repairItemDao = repairItemDao;
    this.sparePartService = sparePartService;
  }

  @Override
  protected BaseDao<RepairItem> selfDao() {
    return repairItemDao;
  }

  @Override
  @Transactional
  public void save(RepairItem entity) {
    try {
      super.save(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  @Override
  @Transactional
  public RepairItem findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  @Override
  public List<RepairItem> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  @Override
  @Transactional
  public void update(RepairItem entity) {
    try {
      super.update(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  @Override
  @Transactional
  public void delete(RepairItem entity) {
    try {
      super.delete(entity);
      sparePartService.increaseAmount(entity.getAmount(), entity.getSparePart().getId());
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Updates the amount of a given {@link RepairItem} and adjusts the related spare part's amount accordingly.
   *
   * @param repairItem The repair item whose amount is to be updated. Must not be null.
   * @param amount     The new amount to set for the repair item.
   *                   This value must be appropriately calculated based on business logic.
   *                   It directly affects the spare part's available amount.
   * @throws Exception If any unexpected error occurs during the update process.
   */
  @Transactional()
  public void setAmount(RepairItem repairItem, int amount) {
    try {
      int newAmount = (repairItem.getAmount() + repairItem.getSparePart().getAmount()) - amount;

      repairItem.getSparePart().setAmount(newAmount);
      repairItem.setAmount(amount);
      repairItemDao.update(repairItem);

    } catch (Exception e) {
      logger.error("Unexpected error in setAmount: {}", e.getMessage());
      throw e;
    }
  }

  /**
   * Creates a new {@link RepairItem} associated with a specified {@link SparePart},
   * setting its amount and price. The method also decreases the available quantity
   * of the related spare part by the specified amount.
   *
   * @param sparePartId the ID of the spare part to be used in the repair item
   * @param amount the quantity of the spare part to associate with the repair item
   * @param price the price to associate with the repair item
   * @return the newly created {@link RepairItem}, or {@code null} if an error occurs
   */
  @Transactional
  public RepairItem CreateRepairItem(Integer sparePartId, int amount, double price) {
    try {
      SparePart sparePart = sparePartService.findById(sparePartId);
      sparePartService.decreaseAmount(amount, sparePartId);
      RepairItem repairItem = new RepairItem(sparePart);
      repairItem.setAmount(amount);
      repairItem.setPrice(price);
      super.save(repairItem);
      return repairItem;
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }
}
