package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.CustomerDao;
import cz.cvut.printer_rental.dao.InvoiceDao;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.exception.NotAvailableException;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.model.QuarterYear;
import cz.cvut.printer_rental.model.PhoneNumber;
import jakarta.transaction.Transactional;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;

@Service
public class CustomerService extends AbstractCrudService<Customer> {

  private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

  // Dao
  private final CustomerDao customerDao;

  // Service
  private final PrinterService printerService;
  private final QuarterYearService quarterYearService;
  private final InvoiceService invoiceService;

  @Autowired
  public CustomerService(
      CustomerDao dao,
      PrinterService printerService,
      InvoiceService invoiceService,
      QuarterYearService quarterYearService) {
    this.customerDao = dao;
    this.printerService = printerService;
    this.invoiceService = invoiceService;
    this.quarterYearService = quarterYearService;
  }

  @Override
  protected BaseDao<Customer> selfDao() {
    return customerDao;
  }

  /**
   * Persists a given Customer entity in the database. This method ensures that
   * the provided Customer is not null and performs additional tasks such as
   * assigning an initial invoice to the customer after successful saving.
   *
   * @param entity the Customer entity to be saved. Must not be {@code null}.
   * @throws NullPointerException if the provided Customer is {@code null}.
   * @throws DuplicatePropertyException if a uniqueness constraint violation occurs.
   * @throws RuntimeException if an unexpected error occurs during the save operation.
   */
  @Override
  @Transactional
  public void save(Customer entity) {
    Objects.requireNonNull(entity, "Customer cannot be null");
    try {
//      TODO !!!! Resetovat unikatnost constraint z duvodu unikatnosti mail ted je neunikat
//      checkForDuplicates(entity);
      super.save(entity);
      invoiceService.initialInvoiceAssigment(entity);
    } catch (DuplicatePropertyException e) {
      logger.warn(e.getMessage());
      throw e;
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw new RuntimeException("Failed to save customer", e);
    }
  }

  /**
   * Updates an existing Customer entity. If the entity exists in the database, it will be updated with the new
   * properties provided in the parameter. The method checks for duplicate properties before updating.
   *
   * @param entity the Customer entity to be updated; must not be null.
   * @throws NullPointerException if the given Customer entity is null.
   * @throws DuplicatePropertyException if there are duplicate properties detected in the provided Customer entity.
   * @throws Exception if any other exception occurs during the update process.
   */
  @Override
  @Transactional
  public void update(Customer entity) {
    Objects.requireNonNull(entity, "Customer cannot be null");
    try {
      checkForDuplicates(entity);
      if (customerDao.exists(entity.getId())) {
        Customer existing = super.findById(entity.getId());
        Objects.requireNonNull(existing);
        existing.copyFrom(entity);
        customerDao.update(existing);
        return;
      }
      super.update(entity);
    } catch (DuplicatePropertyException e) {
      logger.warn(e.getMessage());
      throw e;
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Deletes the specified customer entity. If the customer has a single associated invoice,
   * the invoice is deleted before the customer is removed. If the customer has multiple
   * associated invoices, the method throws an exception to prevent deletion.
   *
   * @param entity the customer entity to be deleted
   * @throws DataIntegrityViolationException if the customer has more than one associated invoice
   */
  @Override
  @Transactional
  public void delete(Customer entity) {
    if (invoiceService.findInvoicesByCustomerId(entity.getId()).size() == 1) {
      invoiceService.delete(invoiceService.findInvoicesByCustomerId(entity.getId()).get(0));
      super.delete(entity);
    }else throw new DataIntegrityViolationException("Custommer "+entity.getName()+" cannot be deleted since there are more than one invoice");
  }

  /**
   * Deletes a customer entity from the database based on its unique identifier.
   * This method retrieves the customer by the given ID and subsequently deletes it.
   *
   * @param id the unique identifier of the customer to be deleted
   * @throws Exception if an error occurs during the deletion process or
   *                   the customer with the specified ID is not found
   */
  @Transactional
  public void deleteById(Integer id) {
    try {
      Customer customer = super.findById(id);
      delete(customer);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }


  /**
   * Retrieves a customer based on the provided company name.
   *
   * @param companyName the name of the company associated with the customer to retrieve
   * @return the {@code Customer} object if found, or {@code null} if no customer is found or an error occurs
   */
  @Transactional
  public Customer getCustomerByCompanyName(String companyName) {
    try {
      return customerDao.findByCompanyName(companyName);
    } catch (Exception e) {
      logger.error("Error occurred while finding customer by company name: {}", companyName);
      return null; // return null if customer is not found or an error occurs
    }
  }


  /**
   * Retrieves a list of customers based on their first name.
   *
   * @param firstName the first name of the customers to search for
   * @return a list of {@code Customer} objects matching the given first name,
   *         or {@code null} if no customers are found or an error occurs
   */
  @Transactional
  public List<Customer> getCustomersByFirstName(String firstName) {
    try {
      return customerDao.findByFirstName(firstName);
    } catch (Exception e) {
      logger.error("Error occurred while finding customers by first name: {}", firstName);
      return null; // return null if no customers are found or an error occurs
    }
  }


  /**
   * Retrieves a list of customers filtered by their last name.
   *
   * @param lastName the last name of the customers to search for.
   * @return a list of {@code Customer} objects matching the specified last name,
   *         or {@code null} if no customers are found or if an error occurs.
   */
  @Transactional
  public List<Customer> getCustomersByLastName(String lastName) {
    try {
      return customerDao.findByLastName(lastName);
    } catch (Exception e) {
      logger.error("Error occurred while finding customers by last name: {}", lastName);
      return null; // return null if no customers are found or an error occurs
    }
  }

  /**
   * Retrieves a customer by their ICO (Identification Code of the Organization).
   *
   * @param ICO the identification code of the organization used to find the customer. Must not be null.
   * @return the {@link Customer} object if a match is found, otherwise returns {@code null}.
   */
  @Transactional
  public Customer getCustomerByICO(String ICO) {
    Objects.requireNonNull(ICO, "ICO cannot be null");
    try {
      return customerDao.findByICO(ICO);
    } catch (Exception e) {
      logger.error("Error occurred while finding customer by ICO: {}", ICO, e);
      return null;
    }
  }

  /**
   * Retrieves a customer by their DIC (Tax Identification Code).
   *
   * @param DIC the DIC (Tax Identification Code) of the customer to retrieve; must not be null.
   * @return the {@code Customer} object associated with the given DIC, or {@code null} if no
   *         customer is found or an error occurs during retrieval.
   */
  @Transactional
  public Customer getCustomerByDIC(String DIC) {
    Objects.requireNonNull(DIC, "DIC cannot be null");
    try {
      return customerDao.findByDIC(DIC);
    } catch (Exception e) {
      logger.error("Error occurred while finding customer by DIC: {}", DIC, e);
      return null;
    }
  }

  /**
   * Retrieves a customer by their email address.
   *
   * @param email the email address of the customer to retrieve; must not be null
   * @return the Customer object associated with the given email, or null if no customer is found or an error occurs
   */
  @Transactional
  public Customer getCustomerByEmail(String email) {
    Objects.requireNonNull(email, "Email cannot be null");
    try {
      return customerDao.findByEmail(email);
    } catch (Exception e) {
      logger.error("Error occurred while finding customer by email: {}", email, e);
      return null;
    }
  }

  /**
   * Retrieves a customer entity based on the provided phone number.
   *
   * @param phoneNumber the phone number used to search for the customer; must not be null
   * @return the customer associated with the given phone number, or {@code null} if no customer is found or an error occurs
   */
  @Transactional
  public Customer getCustomerByPhoneNumber(PhoneNumber phoneNumber) {
    Objects.requireNonNull(phoneNumber, "Phone number cannot be null");
    try {
      return customerDao.findByPhoneNumber(phoneNumber);
    } catch (Exception e) {
      logger.error("Error occurred while finding customer by phone number: {}", phoneNumber, e);
      return null;
    }
  }


  /**
   * Retrieves a list of customers based on the specified quarter and year.
   *
   * @param quarterYear the quarter and year for which customers need to be retrieved.
   * @return a list of customers matching the specified quarter and year, or null if an error occurs.
   */
  @Transactional
  public List<Customer> getCustomersByQuarterYear(QuarterYear quarterYear) {
    try {
      return customerDao.findByQuarterYear(quarterYear);
    } catch (Exception e) {
      logger.error("Error occurred while finding customers by quarter and year: {}", quarterYear);
      return null; // return null if no customers are found or an error occurs
    }
  }


  /**
   * Assigns a printer to a customer. Ensures the printer is not already assigned to a different customer
   * before completing the assignment. Updates the customer and printer association in the database.
   *
   * @param customerID the ID of the customer to whom the printer will be assigned; must not be null.
   * @param printerID the ID of the printer to be assigned to the customer; must not be null.
   * @throws NullPointerException if {@code customerID} or {@code printerID} is null.
   * @throws NotAvailableException if the printer is already assigned to a different customer.
   * @throws Exception if an error occurs during the assignment process.
   */
  @Transactional
  public void assignPrinterToCustomer(Integer customerID, Integer printerID) {
    Objects.requireNonNull(customerID, "Customer ID cannot be null");
    Objects.requireNonNull(printerID, "Printer ID cannot be null");

    try {
      Customer customer = super.findById(customerID);
      Printer printer = printerService.findById(printerID);

      /*
       * IF is printer already assigned to some Customer and the Customer is NOT
       * current customer
       */
      if (printer.getCustomer() != null && !(printer.getCustomer().getId().equals(customer.getId()))) {

        logger.error("Printer ID: {} is not available. Already belongs to Customer ID: {}", printerID,
            printer.getCustomer().getId());
        throw new NotAvailableException(
            "Can not assign Printer ID: " + printerID + " is not available. Already belongs to Customer ID: "
                + printer.getCustomer().getId());
      } else {
        customer.addPrinterToCustomer(printer);
        printerService.assignCustomerToPrinter(customer, printer);
        customerDao.update(customer);
        logger.debug("Successfully assigned printer {} to customer {}", printerID, customerID);

      }
    } catch (Exception e) {
      logger.error("Failed to assign printer {} to customer {}: {}", printerID, customerID, e.getMessage(), e);
      throw e;
    }
  }

  /**
   * Removes a printer from the ownership of a specified customer, ensuring
   * the integrity of the relationship between the entities. The removal is
   * only performed if the printer is actually owned by the provided customer.
   *
   * @param customerID The unique identifier of the customer from whom the printer
   *                   should be removed. Must not be null.
   * @param printerID  The unique identifier of the printer that is to be removed.
   *                   Must not be null.
   * @throws NotAvailableException if the printer does not belong to the specified customer.
   * @throws NullPointerException if either {@code customerID} or {@code printerID} is null.
   * @throws Exception if an error occurs during the process of removing the printer.
   */ /*
   * Zkontroluje existenci entit a integritu. Nepovoli odebrat @Printer pokud
   * skutecne neni ve vlastnictvi @Customer
   */
  @Transactional
  public void removePrinterFromCustomer(Integer customerID, Integer printerID) {
    Objects.requireNonNull(customerID, "Customer ID cannot be null");
    Objects.requireNonNull(printerID, "Printer ID cannot be null");

    try {
      Customer customer = super.findById(customerID);
      Printer printer = printerService.findById(printerID);

      if (!printer.getCustomer().getId().equals(customer.getId())) {
        logger.error("Printer ID: {} is not available. Already belongs to Customer ID: {}}",
            printerID, printer.getCustomer().getId());
        throw new NotAvailableException(
            "Can not remove Printer ID: " + printerID + " is not available. Already belongs to Customer ID: "
                + printer.getCustomer().getId());

      } else {
        customer.removePrinterFromCustomer(printer);
        customerDao.update(customer);
        printer.setCustomer(null);
        printerService.unassignCustomerFromPrinter(printer);
        logger.debug("Successfully removed printer {} from customer {}", printerID, customerID);
      }
    } catch (Exception e) {
      logger.error("Failed to remove printer {} from customer {}: {}", printerID, customerID, e.getMessage(), e);
      throw e;
    }
  }

  /**
   * Checks for duplicate customer records in the database based on specific properties such as
   * company name, ICO, DIC, email, and phone number. If a duplicate is found and it does not match
   * the provided entity's ID, a {@code DuplicatePropertyException} is thrown.
   *
   * @param entity The {@code Customer} object to be checked for duplicates. This parameter must not be null.
   *               Null values will result in a {@code NullPointerException}.
   * @throws DuplicatePropertyException if a duplicate record exists with any matching property.
   */
  private void checkForDuplicates(Customer entity) {
    Objects.requireNonNull(entity); // Kontrola, že entita není null

    Customer existingCustomer = null;

    try {
      // Kontrola duplicity podle názvu firmy
      existingCustomer = customerDao.findByCompanyName(entity.getCompanyName());
    } catch (Exception e) {
      logger.info("No duplicity found for company name: {}", entity.getCompanyName());
    }
    if (existingCustomer != null && !(existingCustomer.getId().equals(entity.getId()))) {
      throw new DuplicatePropertyException(
          "Customer with company name '" + entity.getCompanyName() + "' already exists.");
    }

    try {
      // Kontrola duplicity podle ICO
      existingCustomer = customerDao.findByICO(entity.getIco());
    } catch (Exception e) {
      logger.info("No duplicity found for ICO: {}", entity.getIco());
    }
    if (existingCustomer != null && !(existingCustomer.getId().equals(entity.getId()))) {
      throw new DuplicatePropertyException(
          "Customer with ICO '" + entity.getIco() + "' already exists.");
    }

    try {
      // Kontrola duplicity podle DIC
      existingCustomer = customerDao.findByDIC(entity.getDic());
    } catch (Exception e) {
      logger.info("No duplicity found for DIC: {}", entity.getDic());
    }
    if (existingCustomer != null && !(existingCustomer.getId().equals(entity.getId()))) {
      throw new DuplicatePropertyException(
          "Customer with DIC '" + entity.getDic() + "' already exists.");
    }

    try {
      // Kontrola duplicity podle emailu
      existingCustomer = customerDao.findByEmail(entity.getEmail());
    } catch (Exception e) {
      logger.info("No duplicity found for email: {}", entity.getEmail());
    }
    if (existingCustomer != null && !(existingCustomer.getId().equals(entity.getId()))) {
      throw new DuplicatePropertyException(
          "Customer with email '" + entity.getEmail() + "' already exists.");
    }

    try {
      // Kontrola duplicity podle telefonního čísla
      existingCustomer = customerDao.findByPhoneNumber(entity.getPhoneNumber());
    } catch (Exception e) {
      logger.info("No duplicity found for phone number: {}", entity.getPhoneNumber());
    }
    if (existingCustomer != null && !(existingCustomer.getId().equals(entity.getId()))) {
      throw new DuplicatePropertyException(
          "Customer with phone number '" + entity.getPhoneNumber() + "' already exists.");
    }
  }

}
