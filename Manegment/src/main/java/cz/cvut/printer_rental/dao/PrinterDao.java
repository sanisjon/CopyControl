package cz.cvut.printer_rental.dao;

import cz.cvut.printer_rental.model.*;
import org.springframework.stereotype.Repository;
import jakarta.persistence.NoResultException;

import java.util.List;
import java.util.Objects;

@Repository
public class PrinterDao extends BaseDao<Printer> {
  public PrinterDao() {
    super(Printer.class);
  }

  /**
   * Finds all printers associated with a specific customer.
   *
   * @param customer the customer for whom to retrieve the printers; must not be {@code null}
   * @return a list of printers belonging to the specified customer, or an empty list if no printers are found
   * @throws NullPointerException if the provided {@code customer} is {@code null}
   */
  // Finds all printers belonging to a specific customer
  public List<Printer> findByCustomer(Customer customer) {
    Objects.requireNonNull(customer);
    return em.createNamedQuery("Printer.findByCustomer", Printer.class)
        .setParameter("customer", customer)
        .getResultList();
  }

  /**
   * Retrieves a list of printers by the specified printer model.
   *
   * @param model The printer model to search for. Must not be null.
   * @return A list of printers associated with the given model. If no printers are found, the list will be empty.
   */
  // Finds all printers by model
  public List<Printer> findByModel(PrinterModel model) {
    Objects.requireNonNull(model);
    return em.createNamedQuery("Printer.findByModel", Printer.class)
        .setParameter("model", model)
        .getResultList();

  }

  /**
   * Finds and retrieves a list of printers associated with the specified brand.
   *
   * @param brand the {@link Brand} entity for which the printers are to be found; must not be null
   * @return a list of {@link Printer} entities associated with the specified brand
   * @throws NullPointerException if the {@code brand} parameter is null
   */
  // Finds all printers by brand
  public List<Printer> findByBrand(Brand brand) {
    Objects.requireNonNull(brand);
    return em.createNamedQuery("Printer.findByBrand", Printer.class)
        .setParameter("brand", brand)
        .getResultList();

  }

  /**
   * Finds and retrieves a list of all printers that are not associated with any customer.
   *
   * @return a list of {@link Printer} objects that are currently free (i.e., not assigned to a customer).
   */
  // Finds all free printers
  public List<Printer> findFree() {
    return em.createNamedQuery("Printer.findFree", Printer.class)
        .getResultList();
  }

  /**
   * Finds a printer by its unique serial number.
   *
   * @param serialNumber the unique serial number of the printer to be retrieved; must not be {@code null}.
   * @return the {@link Printer} instance matching the specified serial number, or {@code null} if no such printer exists.
   * @throws NullPointerException if {@code serialNumber} is {@code null}.
   */
  // Finds a printer by serial number
  public Printer findBySerialNumber(String serialNumber) {
    Objects.requireNonNull(serialNumber);
    try {
      return em.createNamedQuery("Printer.findBySerialNumber", Printer.class)
          .setParameter("SerialNumber", serialNumber)
          .getSingleResult();
    } catch (NoResultException e) {
      return null; // Return null if no result is found
    }
  }
}
