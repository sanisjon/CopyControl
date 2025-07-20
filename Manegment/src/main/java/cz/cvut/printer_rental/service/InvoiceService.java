package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.CustomerDao;
import cz.cvut.printer_rental.dao.InvoiceDao;
import cz.cvut.printer_rental.dao.QuarterYearDao;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.model.QuarterYear;
import cz.cvut.printer_rental.model.Customer;
import jakarta.persistence.NoResultException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class InvoiceService extends AbstractCrudService<Invoice> {
  private static final Logger logger = LoggerFactory.getLogger(InvoiceService.class);

  private final InvoiceDao invoiceDao;
  private final QuarterYearDao quarterYearDao;
  private final CustomerDao customerDao;

  private final QuarterYearService quarterYearService;

  @Autowired
  public InvoiceService(
      InvoiceDao invoiceDao,
      QuarterYearDao quarterYearDao,
      CustomerDao customerDao,
      QuarterYearService quarterYearService) {
    this.quarterYearDao = quarterYearDao;
    this.customerDao = customerDao;
    this.invoiceDao = invoiceDao;
    this.quarterYearService = quarterYearService;
  }

  @Override
  protected BaseDao<Invoice> selfDao() {
    return invoiceDao;
  }

  @Transactional
  public void deleteById(Integer id) {
    try {
      Invoice invoice = invoiceDao.find(id);
      super.delete(invoice);
    } catch (Exception e) {
      logger.error(e.getMessage());
      throw e;
    }
  }

  /**
   * Finds and retrieves a list of invoices associated with the given customer ID.
   *
   * @param customerId the unique identifier of the customer whose invoices are to be retrieved.
   * @return a list of {@code Invoice} objects associated with the specified customer,
   * or {@code null} if an error occurs or the customer does not exist.
   */
  @Transactional
  public List<Invoice> findInvoicesByCustomerId(Integer customerId) {
    try {
      Customer customer = customerDao.find(customerId);
      Objects.requireNonNull(customer);
      return invoiceDao.findByCustomer(customer);
    } catch (Exception e) {
      logger.warn("Error finding invoices for customer: {}", customerId, e);
      return null;
    }
  }

  /**
   * Retrieves a list of invoices associated with a given quarter year ID.
   *
   * @param quarterYearId the ID of the quarter year for which invoices are to be retrieved
   * @return a list of {@code Invoice} objects associated with the specified quarter year,
   *         or {@code null} if an error occurs or the quarter year is not found
   */
  @Transactional
  public List<Invoice> findInvoicesByQuarterYearId(Integer quarterYearId) {
    try {
      QuarterYear quarterYear = quarterYearDao.find(quarterYearId);
      Objects.requireNonNull(quarterYear);
      return invoiceDao.findByQuarterYear(quarterYear);
    } catch (Exception e) {
      logger.error("Error finding invoices for quarter year: {}", quarterYearId, e);
      return null;
    }
  }

  /**
   * Retrieves a list of unpaid invoices from the data source.
   * This method wraps the retrieval in a transactional context to ensure proper handling of database interactions.
   * If an error occurs during the operation, it will be logged and the method will return {@code null}.
   *
   * @return a {@code List} of unpaid {@code Invoice} objects if successful, or {@code null} in case of an error.
   */
  @Transactional
  public List<Invoice> findUnpaidInvoices() {
    try {
      return invoiceDao.findUnpaid();
    } catch (Exception e) {
      logger.error("Error finding unpaid invoices.", e);
      return null;
    }
  }

  /**
   * Retrieves a list of all paid invoices from the data source.
   * This method interacts with the data access object to fetch records marked as paid.
   *
   * @return a list of {@code Invoice} objects representing paid invoices,
   *         or {@code null} in case of an error during the retrieval process.
   */
  @Transactional
  public List<Invoice> findPaidInvoices() {
    try {
      return invoiceDao.findPaid();
    } catch (Exception e) {
      logger.error("Error finding paid invoices.", e);
      return null; // or handle exception properly
    }
  }

  /**
   * Retrieves the Invoice with the highest invoice number from the database.
   * If no such Invoice exists or an error occurs, an empty Optional is returned.
   *
   * @return an Optional containing the Invoice with the highest invoice number,
   *         or an empty Optional if no invoice is found or an exception is thrown.
   */
  @Transactional
  public Optional<Invoice> findInvoiceWithHighestInvoiceNumber() {
    try {
      Invoice invoice = invoiceDao.findInvoiceByHighestInvoiceNumber();
      return Optional.of(invoice);
    }catch (Exception e){
      logger.warn("Finding Invoice with highest InvoiceNumber {}", e.getMessage());
      return Optional.empty();
    }
  }
  /**
   * Finds the invoice with the highest invoice number for the specified year.
   *
   * @param year the year for which the invoice with the highest invoice number is to be retrieved
   * @return an {@code Optional} containing the invoice with the highest invoice number for the given year,
   *         or an empty {@code Optional} if no invoice is found
   */
  public Optional<Invoice> findInvoiceWithHighestInvoiceNumberForYear(int year) {
    Invoice invoice = invoiceDao.findInvoiceByHighestInvoiceNumberForYear(year);
    return Optional.ofNullable(invoice);
  }


  /**
   * Retrieves an Invoice entity based on the provided invoice number.
   *
   * @param invoiceNumber the invoice number to search for
   * @return the Invoice entity associated with the given invoice number, or null
   *         if no matching invoice is found or an error occurs
   */
  @Transactional
  public Invoice findByInvoiceNumber(Integer invoiceNumber) {
    try {
      return invoiceDao.findByInvoiceNumber(invoiceNumber);
    }catch (NoResultException e){
      logger.error("No Invoice was found by InvoiceNumber {}",e.getMessage());
      return null;
    }catch (Exception e) {
      logger.error("Find by InvoiceNumber {}",e.getMessage());
      return null;
    }
  }

  /**
   * Finds the actual invoice associated with a given printer, if the printer is
   * connected to a customer. Searches for all invoices related to the customer
   * associated with the printer and returns the one marked as actual.
   *
   * @param printer the Printer object containing information about the associated customer
   * @return an Optional containing the actual Invoice if found, or an empty Optional if no actual Invoice exists
   */ /*
   * This should find Invoice any time if the printer id in poses of some Customer
   */
  @Transactional
  public Optional<Invoice> findActualInvoiceForPrinter(Printer printer) {
    try {
      Objects.requireNonNull(printer);
      // Find all Invoice by Customer and return actual one.
      return invoiceDao.findByCustomer(printer.getCustomer()).stream().filter(Invoice::isActual).findAny();
    } catch (Exception e) {
      logger.error("Find actual Invoice for Customer failed due to: {}", e.getMessage());
      throw e;
    }
  }

  /**
   * Initializes the assignment of an invoice for a given customer.
   * Creates a new invoice, associates it with the current quarter year, and saves it.
   *
   * @param customer the customer for whom the invoice is being initialized
   */
  public void initialInvoiceAssigment(Customer customer) {
    try {
      Invoice invoice = new Invoice(customer);
      QuarterYear curQuarterYear = quarterYearService.getCurrentQuarterYear();
      invoice.setQuarterYear(curQuarterYear);
      super.save(invoice);
    } catch (Exception e) {
      logger.error("Failed to initialize invoice assigment for customer {} EXCEPTION:  {}", customer.getId(),
          e.getMessage());
      throw e;
    }
  }
}
