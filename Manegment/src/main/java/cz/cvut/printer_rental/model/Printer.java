package cz.cvut.printer_rental.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
@Data
@Builder
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Table(name = "PRINTERS")
@NoArgsConstructor

@NamedQueries({
        @NamedQuery(name = "Printer.findByCustomer",
                query = "SELECT p FROM Printer p WHERE p.customer = :customer"),

        @NamedQuery(name = "Printer.findByModel",
                query = "SELECT p FROM Printer p WHERE p.PrinterModel = :model"),

        @NamedQuery(name = "Printer.findByBrand",
                query = "SELECT p FROM Printer p WHERE p.PrinterModel.brand = :brand"),

        @NamedQuery(name = "Printer.findFree",
                query = "SELECT p FROM Printer p WHERE p.customer IS NULL "),
        @NamedQuery(name = "Printer.findBySerialNumber",
                query = "SELECT p FROM Printer p WHERE p.SerialNumber = :SerialNumber")
})

public class Printer extends AbstractEntity {;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonBackReference
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "model_id")
    private PrinterModel PrinterModel;

    @Column
    private double bw_price_per_copy = 0.1;

    @Column
    private double color_price_per_copy = 0.2;

    @Column
    @Basic(optional = true)
    private String IdentificationOfPrinter = "";

    @Column
    @Basic(optional = false)
    private int NumOfBWCopy=0;

    @Column
    @Basic(optional = false)
    private int CURRENTNumOfBWCopy = 0;

    @Column
    @Basic(optional = false)
    private int NumOfColorCopy = 0;

    @Column
    @Basic(optional = false)
    private int CURRENTNumOfColorCopy = 0;

    @Column
    @Basic(optional = false)
    private double rent_price = 500;

    @Column(unique = true)
    @Basic(optional = false)
    private String SerialNumber;

    @Column
    private String ipAddress = null;
    @Column
    private int cyanTonerLevel = 0;
    @Column
    private int magentaTonerLevel = 0;
    @Column
    private int yellowTonerLevel = 0;
    @Column
    private int blackTonerLevel = 0;

    @Column
    private LocalDateTime lastUpdated = LocalDateTime.now();

    @Override
    public String toString() {
        return "Printer{\n" +
                "   Customer=   " + (customer != null ? "\n"+customer.toStringSimple()+'\n' : "\u001B[31mNo CUSTOMER\u001B[0m") + "\n" +
                "   model=" + (PrinterModel != null ? PrinterModel.getModelName() : "\u001B[31mNo MODEL\u001B[0m") + "\n" +
                "       bw_price_per_copy=" + bw_price_per_copy + "\n" +
                "       color_price_per_copy=" + color_price_per_copy + "\n" +
                "       IdentificationOfPrinter='" + IdentificationOfPrinter + "'\n" +
                "       NumOfBWCopy=" + NumOfBWCopy + "\n" +
                "       CURRENTNumOfBWCopy=" + CURRENTNumOfBWCopy + "\n" +
                "       NumOfColorCopy=" + NumOfColorCopy + "\n" +
                "       CURRENTNumOfColorCopy=" + CURRENTNumOfColorCopy + "\n" +
                "       rent_price=" + rent_price + "\n" +
                "       SerialNumber='" + SerialNumber + "'\n" +
                '}';
    }
    public String toStringSimple(){
        return "Printer{\n" +
                "   model=" + (PrinterModel != null ? PrinterModel.getModelName() : "\u001B[31mNo Model\u001B[0m") + "\n" +
                "   CURRENTNumOfBWCopy=" + CURRENTNumOfBWCopy + "\n" +
                "   SerialNumber='" + SerialNumber + "'\n" +
                '}';

    }



    /**
     * Copies the properties of the provided {@code Printer} object into this instance.
     * This method ensures that all relevant fields, such as identification, price,
     * copy counters, rent price, and toner levels, are copied from the specified
     * {@code Printer} instance.
     *
     * @param printerToCopy the {@code Printer} object to copy properties from; must not be null
     * @throws NullPointerException if the {@code printerToCopy} parameter is null
     */
    public void copyFrom(Printer printerToCopy) {
        Objects.requireNonNull(printerToCopy);
//        ID
        this.ipAddress = printerToCopy.getIpAddress();
        this.IdentificationOfPrinter = printerToCopy.getIdentificationOfPrinter();
//        PRICE
        this.bw_price_per_copy = printerToCopy.getBw_price_per_copy();
        this.color_price_per_copy = printerToCopy.getColor_price_per_copy();

//        COPY COUNTER
        this.NumOfBWCopy = printerToCopy.getNumOfBWCopy();
        this.CURRENTNumOfBWCopy = printerToCopy.getCURRENTNumOfBWCopy();
        this.NumOfColorCopy = printerToCopy.getNumOfColorCopy();
        this.CURRENTNumOfColorCopy = printerToCopy.getCURRENTNumOfColorCopy();
        this.rent_price = printerToCopy.getRent_price();

//        TONER
        this.blackTonerLevel = printerToCopy.getBlackTonerLevel();
        this.cyanTonerLevel = printerToCopy.getCyanTonerLevel();
        this.magentaTonerLevel = printerToCopy.getMagentaTonerLevel();
        this.yellowTonerLevel = printerToCopy.getYellowTonerLevel();
    }
}
