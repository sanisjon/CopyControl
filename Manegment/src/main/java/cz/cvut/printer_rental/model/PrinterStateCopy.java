package cz.cvut.printer_rental.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
public class PrinterStateCopy extends AbstractEntity {

    public PrinterStateCopy(Printer printer) {
        this.printer = printer;
        this.numOfBWCopy = printer.getNumOfBWCopy();
        this.currentNumOfBWCopy = printer.getCURRENTNumOfBWCopy();

        this.numOfColorCopy = printer.getNumOfColorCopy();
        this.currentNumOfColorCopy = printer.getCURRENTNumOfColorCopy();

        this.rentPrice = printer.getRent_price();

        this.bwPricePerCopy = printer.getBw_price_per_copy();
        this.colorPricePerCopy = printer.getColor_price_per_copy();
        calculateTotalPrice();
    }
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "printer_id", nullable = false)
    private Printer printer;

    @Column(nullable = false)
    private int numOfBWCopy;

    @Column(nullable = false)
    private int currentNumOfBWCopy;

    @Column(nullable = false)
    private int numOfColorCopy;

    @Column(nullable = false)
    private int currentNumOfColorCopy;

    @Column(nullable = false)
    private double rentPrice;

    @Column(nullable = false)
    private double bwPricePerCopy;

    @Column(nullable = false)
    private double colorPricePerCopy;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    public PrinterStateCopy() {
    }

    private void calculateTotalPrice() {
        this.totalPrice = BigDecimal.valueOf(rentPrice*3
                + (currentNumOfBWCopy-numOfBWCopy)*bwPricePerCopy
                + (currentNumOfColorCopy-numOfColorCopy)*colorPricePerCopy);
    }
}


