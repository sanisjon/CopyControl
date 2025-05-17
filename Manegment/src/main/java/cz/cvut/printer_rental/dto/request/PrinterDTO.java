package cz.cvut.printer_rental.dto.request;
import cz.cvut.printer_rental.model.Printer;

import java.time.LocalDateTime;

public record PrinterDTO(
        String brand,
        String modelName,
        double bwPricePerCopy,
        double colorPricePerCopy,
        String identificationOfPrinter,
        int numOfBWCopy,
        int currentNumOfBWCopy,
        int numOfColorCopy,
        int currentNumOfColorCopy,
        double rentPrice,
        String serialNumber,
        String ipAddress,
        int cyanTonerLevel,
        int magentaTonerLevel,
        int yellowTonerLevel,
        int blackTonerLevel,
        LocalDateTime lastUpdated
) {
    public PrinterDTO(Printer printer) {
        this(
                printer != null && printer.getPrinterModel() != null &&
                        printer.getPrinterModel().getBrand() != null ?
                        printer.getPrinterModel().getBrand().getBrandName() : null,

                printer != null && printer.getPrinterModel() != null ?
                        printer.getPrinterModel().getModelName() : null,

                printer != null ? printer.getBw_price_per_copy() : 0.0,
                printer != null ? printer.getColor_price_per_copy() : 0.0,
                printer != null ? printer.getIdentificationOfPrinter() : null,
                printer != null ? printer.getNumOfBWCopy() : 0,
                printer != null ? printer.getCURRENTNumOfBWCopy() : 0,
                printer != null ? printer.getNumOfColorCopy() : 0,
                printer != null ? printer.getCURRENTNumOfColorCopy() : 0,
                printer != null ? printer.getRent_price() : 0.0,
                printer != null ? printer.getSerialNumber() : null,
                printer != null ? printer.getIpAddress() : null,
                printer != null ? printer.getCyanTonerLevel() : 0,
                printer != null ? printer.getMagentaTonerLevel() : 0,
                printer != null ? printer.getYellowTonerLevel() : 0,
                printer != null ? printer.getBlackTonerLevel() : 0,
                printer != null ? printer.getLastUpdated():null
        );
    }
}
