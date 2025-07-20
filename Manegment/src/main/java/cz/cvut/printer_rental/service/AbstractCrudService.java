package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

public abstract class AbstractCrudService<T> implements CrudService<T> {

  private static final Logger logger = LoggerFactory.getLogger(AbstractCrudService.class);

  /**
   * Provides a reference to the specific {@link BaseDao} instance responsible for
   * handling the persistence operations of the respective entity type.
   *
   * @return an instance of {@link BaseDao} for the entity type {@code T}.
   */
  protected abstract BaseDao<T> selfDao();

  /**
   * Saves the given entity to the database. Ensures that the entity is not null
   * before proceeding with persistence. Logs success and errors during the save
   * operation.
   *
   * @param entity the entity to save; must not be null
   * @throws NullPointerException if the entity is null
   * @throws RuntimeException if an error occurs during the save operation
   */
  @Override
  @Transactional
  public void save(T entity) {
    Objects.requireNonNull(entity, "Entity cannot be null");
    try {
      selfDao().persist(entity);
      logger.info("Saved entity: {}", entity);
    } catch (Exception e) {
      logger.error("Error saving entity: {}", entity, e);
      throw e;
    }
  }

  /**
   * Finds an entity by its ID.
   *
   * This method retrieves an entity of type {@code T} using the provided ID.
   * It ensures that the ID is not null before proceeding, and logs necessary
   * details during the execution. The method is executed in a read-only transactional context.
   *
   * @param id the ID of the entity to find; must not be {@code null}
   * @return the found entity of type {@code T}, or {@code null} if no entity exists for the given ID
   * @throws NullPointerException if {@code id} is {@code null}
   * @throws RuntimeException if an error occurs while retrieving the entity
   */
  @Override
  @Transactional(readOnly = true)
  public T findById(Integer id) {
    Objects.requireNonNull(id, "ID cannot be null");
    try {
      T entity = selfDao().find(id);
      return entity;
    } catch (Exception e) {
      logger.error("Error finding entity by ID: {}", id, e);
      throw e;
    }
  }

  /**
   * Retrieves all entities of type T from the database.
   *
   * @return a list containing all entities of type T, or an empty list if no entities are found.
   * @throws RuntimeException if an error occurs while retrieving the entities.
   */
  @Override
  @Transactional(readOnly = true)
  public List<T> findAll() {
    try {
      List<T> entities = selfDao().findAll();
      return entities;
    } catch (Exception e) {
      logger.error("Error finding all entities", e);
      throw e;
    }
  }

  /**
   * Updates the given entity.
   * This method ensures that the provided entity is not null and delegates
   * the update operation to the DAO layer. Logs the operation's success
   * or failure.
   *
   * @param entity the entity to update, must not be null
   * @throws NullPointerException if the provided entity is null
   * @throws Exception if there is an error during the update operation
   */
  @Override
  @Transactional
  public void update(T entity) {
    Objects.requireNonNull(entity, "Entity cannot be null");
    try {
      selfDao().update(entity);
      logger.info("Updated entity: {}", entity);
    } catch (Exception e) {
      logger.error("Error updating entity: {}", entity, e);
      throw e;
    }
  }

  /**
   * Deletes the given entity from the data store.
   * If the entity does not exist, no operation will be performed.
   *
   * @param entity the entity to delete; must not be null
   * @throws NullPointerException if the entity is null
   * @throws RuntimeException if an error occurs during the delete operation
   */
  @Override
  @Transactional
  public void delete(T entity) {
    Objects.requireNonNull(entity, "Entity cannot be null");
    try {
      selfDao().remove(entity);
      logger.info("Deleted entity: {}", entity);
    } catch (Exception e) {
      logger.error("Error deleting entity: {}", entity, e);
      throw e;
    }
  }
}