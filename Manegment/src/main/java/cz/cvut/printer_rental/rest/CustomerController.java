package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.rest.util.RestUtils;
import cz.cvut.printer_rental.rest.util.CustomerUtils;
import cz.cvut.printer_rental.exception.DuplicatePropertyException;
import cz.cvut.printer_rental.service.CustomerService;
import cz.cvut.printer_rental.model.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/customers")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class CustomerController {
  private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

  private final CustomerService customerService;

  @Autowired
  public CustomerController(CustomerService customerService) {
    this.customerService = customerService;
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<List<Customer>> getAllCustomers(
      @RequestParam(required = false) String companyName,
      @RequestParam(required = false) String firstName,
      @RequestParam(required = false) String lastName,
      @RequestParam(required = false) String ico,
      @RequestParam(required = false) String dic,
      @RequestParam(required = false) String email

  ) {

    List<Customer> customers = Collections.emptyList();

    // TODO: More sophisticated where it is possible to have more than 1 query
    if (companyName != null) {
      customers = CustomerUtils.getCustomerList(customerService.getCustomerByCompanyName(companyName));
    } else if (firstName != null) {
      customers = customerService.getCustomersByFirstName(firstName);
    } else if (lastName != null) {
      customers = customerService.getCustomersByLastName(lastName);
    } else if (ico != null) {
      customers = CustomerUtils.getCustomerList(customerService.getCustomerByICO(ico));
    } else if (dic != null) {
      customers = CustomerUtils.getCustomerList(customerService.getCustomerByDIC(dic));
    } else if (email != null) {
      customers = CustomerUtils.getCustomerList(customerService.getCustomerByEmail(email));
    } else {
      customers = customerService.findAll();
    }

    if (customers.isEmpty()) {
      logger.warn("No customers found");
      return ResponseEntity.ok(Collections.emptyList());
    }

    return ResponseEntity.ok(customers);
  }

  @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Customer> getCustomer(@PathVariable Integer id) {
    Customer customer = customerService.findById(id);
    if (customer == null) {
      logger.warn("Customer not found with id {}", id);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    return ResponseEntity.ok(customer);
  }

  // Create
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Map<String, String>> createCustomer(@RequestBody Customer customer) {
    Map<String, String> response = new HashMap<>();
    try {
      customerService.save(customer);
      logger.debug("Customer created: {}", customer);
      response.put("message", "Customer created successfully");
      return new ResponseEntity<>(response, HttpStatus.CREATED);
    } catch (Exception e) {
      logger.error("Error creating customer: {}", e.getMessage());
      response.put("message", "Error creating customer: " + e.getMessage());
      return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }


  // Update
  @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Map<String, String>> updateCustomer(@PathVariable Integer id, @RequestBody Customer customer) {
    Map<String, String> response = new HashMap<>();
    try {
      customer.setId(id);
      customerService.update(customer);
      logger.debug("Customer updated: {}", customer);
      response.put("message", "Customer updated successfully");
      return new ResponseEntity<>(response, HttpStatus.OK);
    } catch (Exception e) {
      logger.error("Error updating customer: {}", e.getMessage());
      response.put("message", "Error updating customer: " + e.getMessage());
      return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }



  // Delete
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping(path = "/{id}")
  public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable Integer id) {
    Map<String, String> response = new HashMap<>();
    try {
      customerService.deleteById(id);
      logger.debug("Customer deleted with id: {}", id);
      response.put("message", "Customer deleted successfully");
      return new ResponseEntity<>(response, HttpStatus.OK);
    } catch (Exception e) {
      logger.error("Error deleting customer with id {}: {}", id, e.getMessage());
      response.put("message", "Error deleting customer: " + e.getMessage());
      return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }



  // Custom
  @PostMapping(path = "/assign-printer/{customerId}/{printerId}")
  public ResponseEntity<Void> assignPrinterToCustomer(@PathVariable Integer customerId,
      @PathVariable Integer printerId) {
    customerService.assignPrinterToCustomer(customerId, printerId);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @PostMapping(path = "/remove-printer/{customerId}/{printerId}")
  public ResponseEntity<Void> removePrinterFromCustomer(@PathVariable Integer customerId,
      @PathVariable Integer printerId) {
    customerService.removePrinterFromCustomer(customerId, printerId);
    return new ResponseEntity<>(HttpStatus.NO_CONTENT);
  }
}