package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.ModelDao;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.model.Brand;
import cz.cvut.printer_rental.model.Model;
import cz.cvut.printer_rental.model.PrinterModel;
import cz.cvut.printer_rental.model.SparePartModel;
import jakarta.persistence.Access;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Table;
import jakarta.transaction.Transactional;
import lombok.Locked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.method.P;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ModelService extends AbstractCrudService<Model> {
  private final ModelDao modelDao;
  private static final Logger logger = LoggerFactory.getLogger(ModelService.class);

  @Autowired
  public ModelService(ModelDao modelDao) {
    this.modelDao = modelDao;
  }

  @Override
  protected BaseDao<Model> selfDao() {
    return modelDao;
  }

  /**
   * Saves the provided Model entity to the database. This method ensures that the
   * entity is not null, checks for duplicates, and delegates the save operation
   * to the parent class. In case of a duplicate property, a DuplicatePropertyException
   * is thrown. Any other encountered exceptions are logged and rethrown.
   *
   * @param entity the Model entity to be saved. Must not be null.
   * @throws NullPointerException if the provided entity is null.
   * @throws DuplicatePropertyException if a duplicate property is detected during the save operation.
   * @throws Exception if any other exception occurs during the save operation.
   */
  @Override
  @Transactional
  public void save(Model entity) {
    Objects.requireNonNull(entity, "Model entity cannot be null");
    try {
      Objects.requireNonNull(modelDao);
      checkForDuplicates(entity);
      super.save(entity);
    } catch (DuplicatePropertyException e) {
      throw new DuplicatePropertyException(e.getMessage());
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Retrieves all instances of the Model from the database.
   *
   * @return a list of all Model entities, or {@code null} if an exception occurs during retrieval.
   */
  @Override
  @Transactional
  public List<Model> findAll() {
    try {
      return super.findAll();
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Updates the given model entity in the database. This method ensures that the entity is not null
   * and checks for duplicates before performing the update. If any exceptions occur during the update
   * process, they are logged and re-thrown.
   *
   * @param entity the model entity to be updated; must not be null
   * @throws NullPointerException if the provided entity is null
   * @throws Exception if an error occurs during the update process
   */
  @Override
  @Transactional
  public void update(Model entity) {
    Objects.requireNonNull(entity, "Model entity cannot be null");
    try {
      checkForDuplicates(entity);
      super.update(entity);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Deletes an entity identified by its unique ID from the database.
   *
   * This method fetches the entity by its ID and deletes it. If an error
   * occurs during the deletion process, it logs the error and rethrows the exception.
   *
   * @param id the unique identifier of the entity to be deleted
   */
  @Transactional
  public void deleteById(Integer id) {
    try {
      Model modelToDelete = super.findById(id);
      super.delete(modelToDelete);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Retrieves a list of all printer models from the data source.
   *
   * @return a list of {@link PrinterModel} objects if available,
   *         or {@code null} in case of an exception.
   */
  @Transactional
  public List<PrinterModel> getPrinterModels() {
    try {
      return findAll().stream()
          .filter(model -> model instanceof PrinterModel)
          .map(model -> (PrinterModel) model)
          .collect(Collectors.toList());
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves a list of all spare part models by filtering and mapping
   * the collection of models to include only instances of {@code SparePartModel}.
   *
   * @return a {@code List} of {@code SparePartModel} objects, or {@code null}
   * if an exception occurs during the retrieval process.
   */
  @Transactional
  public List<SparePartModel> getSparePartModels() {
    try {
      return findAll().stream()
          .filter(model -> model instanceof SparePartModel)
          .map(model -> (SparePartModel) model)
          .collect(Collectors.toList());
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves a list of spare part models associated with the specified printer model ID.
   *
   * @param modelId the ID of the printer model for which to retrieve the associated spare part models.
   * @return a list of {@code SparePartModel} objects associated with the specified printer model,
   *         or {@code null} if the model is not found, is not a {@code PrinterModel}, or if an error occurs.
   */
  @Transactional
  public List<SparePartModel> getSparePartModelsForPrinterModelById(Integer modelId) {
    try {
      Model model = super.findById(modelId);

      if (!(model instanceof PrinterModel printerModel)) {
        logger.error("Model with ID {} is not a PrinterModel", modelId);
        return null; // or handle as needed, maybe return an empty list
      }
      return printerModel.getSparePartsModels();
    } catch (Exception e) {
      logger.error("Error occurred while retrieving spare part models for printer model with ID {}", modelId);
      return null; // return null or handle the error case as needed
    }
  }

  /**
   * Retrieves a Model entity by its name.
   *
   * @param modelName the name of the model to retrieve.
   * @return the Model entity matching the given name,
   *         or {@code null} if no such model exists or an error occurs.
   */
  @Transactional
  public Model getModelByName(String modelName) {
    try {
      return modelDao.findByModelName(modelName);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return null;
    }
  }

  /**
   * Retrieves a {@link SparePartModel} instance by its unique identifier.
   *
   * @param modelId the unique identifier of the model to retrieve, must not be null.
   * @return the {@link SparePartModel} instance if found and valid, or {@code null} if
   *         no such model exists or an error occurs during retrieval.
   */
  @Transactional
  public SparePartModel getSparePartModelByID(Integer modelId) {
    try {
      Model model = super.findById(modelId);

      if (!(model instanceof SparePartModel sparePartModel)) {
        logger.error("Model with ID {} is not a SparePartModel", modelId);
        return null; // or handle as needed
      }
      return sparePartModel;
    } catch (Exception e) {
      logger.error("Error occurred while retrieving spare part model with ID {}", modelId);
      return null; // return null or a default value if necessary
    }
  }

  /**
   * Retrieves a {@code PrinterModel} by its unique identifier.
   *
   * @param modelId the unique identifier of the printer model to retrieve
   * @return the {@code PrinterModel} associated with the given ID or {@code null}
   *         if the model does not exist, is not a {@code PrinterModel}, or an error occurs
   */
  @Transactional
  public PrinterModel getPrinterModelByID(Integer modelId) {
    try {
      Model model = super.findById(modelId);

      if (!(model instanceof PrinterModel printerModel)) {
        logger.error("Model with ID {} is not a PrinterModel", modelId);
        return null; // or handle as needed
      }
      return printerModel;
    } catch (Exception e) {
      logger.error("Error occurred while retrieving printer model with ID {}", modelId);
      return null; // return null or a default value if necessary
    }
  }

  /**
   * Assigns a specified brand to a given model and updates the associated model in the database.
   *
   * @param model The model object to which the brand will be assigned.
   * @param brand The brand object to be assigned to the model.
   * @throws Exception If an error occurs during the assignment process.
   */
  @Transactional
  public void AssignBrandToModel(Model model, Brand brand) {
    try {
      model.setBrand(brand);
      modelDao.update(model);
      logger.info("Model with ID {} assigned to {}", model.getId(), brand.getId());
    } catch (Exception e) {
      logger.error("Error occurred while assigning model to brand: Model ID {} and Brand ID {}",
          model.getId(), brand.getId(), e);
      throw e;
    }

  }

  /**
   * Checks the provided model entity for duplicates based on its EAN (European Article Number).
   * Ensures that no other entity with the same EAN exists in the system with a different ID.
   *
   * @param entity the model entity to be checked for duplicates; must not be null.
   * @throws NullPointerException if the provided entity is null.
   * @throws DuplicatePropertyException if a duplicate entity with the same EAN
   *                                    but a different ID is found.
   */
  private void checkForDuplicates(Model entity) {
    Objects.requireNonNull(entity); // Kontrola, že entita není null

    Model existingModel = null;
    try {
      // Snaží se najít existující model podle EAN
      existingModel = modelDao.findByEAN(entity.getEAN());
    } catch (Exception e) {
      // Pokud není nalezen žádný model, vypíše se zpráva
      logger.info("No duplicity found for EAN: {}", entity.getEAN());
    }

    // Pokud existuje model a má jiný ID, vyvolá se výjimka
    if (existingModel != null && !existingModel.getId().equals(entity.getId())) {
      throw new DuplicatePropertyException("Model with EAN " + entity.getEAN() + " already exists.");
    }
  }

}
