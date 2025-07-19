package cz.cvut.printer_rental.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import cz.cvut.printer_rental.exception.AlreadyPresentException;
import cz.cvut.printer_rental.exception.NotAvailableException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.*;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Access(AccessType.FIELD)
@Data

@NamedQueries({
    @NamedQuery(name = "Customer.findByCompanyName", query = "SELECT c FROM Customer c WHERE c.companyName = :companyName"),
    @NamedQuery(name = "Customer.findByFirstName", query = "SELECT c FROM Customer c WHERE c.firstName = :firstName"),
    @NamedQuery(name = "Customer.findByLastName", query = "SELECT c FROM Customer c WHERE c.lastName = :lastName"),
    @NamedQuery(name = "Customer.findByQuarterYear", query = "SELECT DISTINCT i.customer FROM Invoice i WHERE i.quarterYear = :quarterYear"),

    @NamedQuery(name = "Customer.findByICO", query = "SELECT c FROM Customer c WHERE c.ico = :ico"),
    @NamedQuery(name = "Customer.findByDIC", query = "SELECT c FROM Customer c WHERE c.dic = :dic"),
    @NamedQuery(name = "Customer.findByEmail", query = "SELECT c FROM Customer c WHERE c.email = :email"),
    @NamedQuery(name = "Customer.findByPhoneNumber", query = "SELECT c FROM Customer c WHERE c.phoneNumber = :phoneNumber"),
})

public class Customer extends AbstractEntity {

  @Column(name = "company", unique = true)
  private String companyName;

  @Column(name = "firstname")
  private String firstName;

  @Column(name = "lastname")
  private String lastName;

  @Column(name = "ICO", unique = true)
  private String ico;

  @Column(name = "DIC", unique = true)
  private String dic;

  @Embedded
  @Basic(optional = false)
  private Address address;

  @Basic(optional = false)
  //TODO Reset unique, dej ho tam zpatky z duvodu uniq mailu
  @Column(name = "email", nullable = false)
  private String email;

  @Embedded
  @Basic(optional = false)
  @Column(unique = true)
  private PhoneNumber phoneNumber;

  @OneToMany(mappedBy = "customer")
  @JsonIgnore
  private List<Printer> printers;

  /**
   * Adds a printer to the customer's list of printers. If the printer with the same ID already exists,
   * an exception is thrown to prevent duplicate entries.
   *
   * @param printer the printer object to be associated with the customer. Must not be null.
   * @throws NullPointerException if the printer is null.
   * @throws AlreadyPresentException if the customer already has a printer with the same ID.
   */
  public void addPrinterToCustomer(Printer printer) {
    Objects.requireNonNull(printer, "Printer cannot be null");
    if (printers == null) {
      printers = new ArrayList<>();
    }
    final Optional<Printer> existing = printers.stream().filter(p -> p.getId().equals(printer.getId())).findAny();
    if (existing.isPresent()) {
      throw new AlreadyPresentException(
          String.format("Customer with ID %d already has printer: %s", this.getId(), printer.toStringSimple()));
    } else {
      printers.add(printer);
    }
  }

  /**
   * Removes a specified printer from the customer's list of printers. Throws an exception if the printer
   * is not associated with the customer or if the customer has no printers.
   *
   * @param printer the {@code Printer} instance to be removed from the customer's list of printers.
   *                Must not be {@code null}.
   * @throws NullPointerException if the provided {@code printer} is {@code null}.
   * @throws NotAvailableException if the customer has no printers or if the specified printer
   *         is not found in the customer's list of printers.
   */
  public void removePrinterFromCustomer(Printer printer) {
    Objects.requireNonNull(printer, "Printer cannot be null");
    if (printers == null) {
      throw new NotAvailableException(String.format("Customer with ID %d has no printers", this.getId()));
    }
    final Optional<Printer> existing = printers.stream().filter(p -> p.getId().equals(printer.getId())).findAny();
    if (existing.isPresent()) {
      final Iterator<Printer> iterator = printers.iterator();
      while (iterator.hasNext()) {
        final Printer currentPrinter = iterator.next();
        if (currentPrinter.getId().equals(printer.getId())) {
          iterator.remove();
          break;
        }
      }
    } else {
      throw new NotAvailableException(
          String.format("Customer with ID %d has no printer: %s", this.getId(), printer.toStringSimple()));
    }
  }

  /**
   * Copies all properties from the specified {@code Customer} instance to the current instance.
   *
   * @param newCustomer the source {@code Customer} instance from which to copy properties.
   *                    Must not be {@code null}.
   * @throws NullPointerException if {@code newCustomer} is {@code null}.
   */
  public void copyFrom(Customer newCustomer) {
    Objects.requireNonNull(newCustomer);
    this.companyName = newCustomer.getCompanyName();
    this.firstName = newCustomer.getFirstName();
    this.lastName = newCustomer.getLastName();
    this.ico = newCustomer.getIco();
    this.dic = newCustomer.getDic();
    this.address = newCustomer.getAddress();
    this.email = newCustomer.getEmail();
    this.phoneNumber = newCustomer.getPhoneNumber();
  }

  /**
   * Retrieves the name of the entity based on available data.
   * If both first name and last name are present, it returns the combination of first name and last name separated by a space.
   * If only company name is present, it returns the company name.
   * If none of these are available, it returns an empty string.
   *
   * @return A string representing the full name, company name, or an empty string if no data is available.
   */
  public String getName(){
    return
    (firstName != null && lastName != null) ? firstName + " " + lastName : (companyName != null) ? companyName : "";
  }
  @Override
  public String toString() {
    return "Customer{\n" +
        "   companyName='" + companyName + "'\n" +
        "   firstName='" + firstName + "'\n" +
        "   lastName='" + lastName + "'\n" +
        "   ico='" + ico + "'\n" +
        "   DIC='" + dic + "'\n" +
        "   address=" + address + "\n" +
        "   email='" + email + "'\n" +
        "   phoneNumber=" + phoneNumber + "\n" +
        "   printers= " + (printers != null ? "\n" + printers.stream()
            .map(printer -> "      " + printer.toStringSimple())
            .collect(Collectors.joining("\n")) : "\u001B[31m<null>\u001B[0m")
        + "\n" +
        "}";
  }

  public String toStringSimple() {
    return "   companyName='" + companyName + "'\n" +
        "   firstName='" + firstName + "'\n" +
        "   lastName='" + lastName + "'\n" +
        "   printers= " + (printers != null ? printers.size() : "\u001B[31m<null>\u001B[0m") + "\n";
  }
}
