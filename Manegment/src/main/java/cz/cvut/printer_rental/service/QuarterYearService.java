package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.QuarterYearDao;
import cz.cvut.printer_rental.exception.AlreadyExistsException;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.model.Month;
import cz.cvut.printer_rental.model.QuarterYear;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class QuarterYearService extends AbstractCrudService<QuarterYear> {
  private static final Logger logger = LoggerFactory.getLogger(QuarterYearService.class);
  private final QuarterYearDao quarterYearDao;

  @Autowired
  public QuarterYearService(QuarterYearDao quarterYearDao) {
    this.quarterYearDao = quarterYearDao;
  }

  @Override
  @Transactional
  protected BaseDao<QuarterYear> selfDao() {
    return quarterYearDao;
  }

  @Override
  @Transactional
  public void save(QuarterYear entity) {
    try {
      checkUnique(entity);
      super.save(entity);
    } catch (DuplicatePropertyException e) {
      logger.error(e.getMessage());
      throw e;
    } catch (Exception e) {
      logger.error("Error occurred while saving entity: {}", entity, e);
      throw e;
    }
  }

  /**
   * Retrieves a QuarterYear entity by its unique identifier.
   *
   * @param id the unique identifier of the QuarterYear entity to be retrieved.
   * @return the QuarterYear entity associated with the specified identifier,
   *         or {@code null} if an error occurs or the entity is not found.
   */
  @Override
  @Transactional
  public QuarterYear findById(Integer id) {
    try {
      return super.findById(id);
    } catch (Exception e) {
      logger.error("Error occurred while finding entity by ID: {}", id, e);
      return null; // Returning null for methods that return an object
    }
  }

  /**
   * Retrieves all records of QuarterYear from the database.
   *
   * @return a list of QuarterYear objects if the operation is successful, or {@code null} if an exception occurs.
   */
  @Override
  @Transactional
  public List<QuarterYear> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error("Error occurred while finding all entities", e);
      return null; // Returning null for methods that return a list
    }
  }

  /**
   * Updates the specified QuarterYear entity. Ensures that the entity's unique
   * constraints are not violated before persisting the update to the database.
   * If a duplicate property conflict occurs, a DuplicatePropertyException
   * is thrown. Any other unexpected exceptions are logged and rethrown.
   *
   * @param entity the QuarterYear entity to be updated. Must not violate
   *               unique constraints defined for the entity.
   * @throws DuplicatePropertyException if the update violates unique
   *                                    constraints of the entity.
   * @throws Exception for any other unexpected issues occurring during the
   *                   update process.
   */
  @Override
  @Transactional
  public void update(QuarterYear entity) {
    try {
      checkUnique(entity);
      super.update(entity);
    } catch (DuplicatePropertyException e) {
      logger.error(e.getMessage());
      throw e;
    } catch (Exception e) {
      logger.error("Error occurred while updating entity: {}", entity, e);
      throw e;
    }
  }

  /**
   * Deletes the specified QuarterYear entity from the database.
   * This method overrides the parent class's delete method and includes
   * additional error handling to log exceptions during the delete operation.
   *
   * @param entity the QuarterYear entity to be deleted. Must not be null.
   *        If the entity does not exist in the database or an error occurs
   *        during the delete operation, an exception will be logged and re-thrown.
   */
  @Override
  @Transactional
  public void delete(QuarterYear entity) {
    try {
      super.delete(entity);
    } catch (Exception e) {
      logger.error("Error occurred while deleting entity: {}", entity, e);
      throw e; // Re-throwing the exception for void methods
    }
  }

  /**
   * Retrieves a QuarterYear object based on the specified year and last month.
   *
   * @param year  the year for which the QuarterYear is being queried
   * @param month the last month of the QuarterYear being queried (as an integer)
   * @return the QuarterYear object matching the given year and last month,
   *         or {@code null} if no matching record is found or an error occurs
   */
  @Transactional
  public QuarterYear findByYearAndLastMonth(int year, int month) {
    try {
      Month m = Month.fromNumber(month);
      Objects.requireNonNull(m);
      return quarterYearDao.findByYearAndLastMonth(year, m);
    } catch (EmptyResultDataAccessException e) {
      logger.warn("No QuarterYear year: {} lastMonth: {} found", year, month);
      return null;
    } catch (Exception e) {
      logger.error("Error occurred while findByYearAndMonth: {} {}", year, month, e);
      return null;
    }
  }

  /**
   * Finds a {@code QuarterYear} by the specified year and the first month of the quarter.
   *
   * @param year the year for which the {@code QuarterYear} is to be retrieved
   * @param month the first month of the quarter, represented as an integer (e.g., 1 for January)
   * @return a {@code QuarterYear} object if found; otherwise, {@code null} if no result is found
   */
  @Transactional
  public QuarterYear findByYearAndFirstMonth(int year, int month) {
    try {
      Month m = Month.fromNumber(month);
      Objects.requireNonNull(m);
      return quarterYearDao.findByYearAndFirstMonth(year, m);
    } catch (InvalidDataAccessApiUsageException e) {
      logger.warn("No result found findByYearAndFirstMonth: {} {}", year, month);
      return null;
    } catch (Exception e) {
      logger.error("Problem occurred while findByYearAndFirstMonth: {} {}", year, month);
      return null;
    }
  }

  /**
   * Calculates and retrieves the next {@code QuarterYear} based on the given {@code QuarterYear}.
   * If the next {@code QuarterYear} does not exist in the database, it creates a new one,
   * persists it, and then returns it.
   *
   * @param quarterYear the current {@code QuarterYear} used to determine the next quarter year;
   *                    must not be {@code null}.
   *
   * @return the {@code QuarterYear} for the next quarter, either retrieved from the database
   *         or newly created; returns {@code null} if an unexpected error occurs.
   */
  @Transactional
  public QuarterYear getNextQuarterYear(QuarterYear quarterYear) {
    try {
      Objects.requireNonNull(quarterYear, "Input QuarterYear must not be null");

      int currentYear = quarterYear.getCurrentYear();
      Month lastMonth = quarterYear.getLastMonth();

      int nextStartMonthNumber = (lastMonth.getMonthNumber() + 2) % 12 + 1;

      int nextYear = currentYear + (nextStartMonthNumber < lastMonth.getMonthNumber() ? 1 : 0);

      // Finds next quarterYear
      QuarterYear next = findByYearAndLastMonth(nextYear, nextStartMonthNumber);
      if (next == null) {
        // Create new QY if does not exist
        int firstMonthOfNextQuarter = (lastMonth.getMonthNumber() % 12) + 1;
        next = new QuarterYear(nextYear, firstMonthOfNextQuarter);
        quarterYearDao.persist(next);

        logger.debug("Created new QuarterYear: {}", next);
      }
      return next;
    } catch (Exception e) {
      logger.error("Error occurred while getting next quarter year", e);
      return null;
    }
  }
  /**
   * Retrieves the current QuarterYear based on the real local time.
   * This method determines the current year and the corresponding quarter
   * based on the current date and time. If a QuarterYear for the calculated
   * parameters is not found, a new QuarterYear instance is created and saved.
   *
   * @return the QuarterYear object corresponding to the current local time. If not found,
   *         it creates, saves, and returns a new QuarterYear object.
   */ /*
  Return QuarterYear based on REAL Local time
   */
  @Transactional
  public QuarterYear getCurrentQuarterYear() {
    try {
      LocalDateTime nowDateTime = LocalDateTime.now();
      int currentYear = nowDateTime.getYear();
      int currentMonth = nowDateTime.getMonthValue();
      QuarterYear quarterYear = findByYearAndFirstMonth(currentYear, currentMonth);
      if (quarterYear == null) {
        logger.warn("No QuarterYear found for year: {} and lastMonth: {}. Creating NEW", currentYear, currentMonth);
        QuarterYear newQuarterYear = new QuarterYear(currentYear, currentMonth);
        save(newQuarterYear);
        return newQuarterYear;
      } else {
        return quarterYear;
      }
    } catch (Exception e) {
      logger.error("Error occurred while getting current quarter year : {}", e.getMessage());
      throw e;
    }
  }

  /**
   * Checks if a given {@code QuarterYear} entity is unique within the data store.
   * This method retrieves all existing records and verifies that there are no duplicates
   * based on the current year, first month, and last month properties.
   *
   * @param entity the {@code QuarterYear} entity to check for uniqueness. It
   *               contains the properties to compare against existing records.
   * @throws DuplicatePropertyException if a {@code QuarterYear} with the same
   *                                    current year, first month, and last month is found.
   */
  @Transactional(readOnly = true)
  protected void checkUnique(QuarterYear entity) {
    List<QuarterYear> quarterYears = quarterYearDao.findAll(); // Získáme všechny existující záznamy

    // Pokud existuje alespoň jeden záznam se stejnými hodnotami, vyhodíme výjimku
    boolean isDuplicate = quarterYears.stream()
        .anyMatch(q -> q.getCurrentYear() == entity.getCurrentYear() &&
            q.getFirstMonth() == entity.getFirstMonth() &&
            q.getLastMonth() == entity.getLastMonth());

    if (isDuplicate) {
      throw new DuplicatePropertyException(
          String.format("QuarterYear with year %d, firstMonth %s, and lastMonth %s already exists.",
              entity.getCurrentYear(),
              entity.getFirstMonth(),
              entity.getLastMonth()));
    }
  }

}
