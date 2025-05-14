package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.PrinterStateCopy;

public record PrinterStateCopyDTO (
        String brand,
        String modelName,
        String identificationOfPrinter,
        int numOfBWCopy,
        int currentNumOfBWCopy,
        int numOfColorCopy,
        int currentNumOfColorCopy,
        Double pricePerBwCopy,
        Double pricePerColorCopy,
        double rentPrice,
        String serialNumber
){
    public PrinterStateCopyDTO(PrinterStateCopy copy){
        this(
                // brand
                copy != null
                        && copy.getPrinter() != null
                        && copy.getPrinter().getPrinterModel() != null
                        ? copy.getPrinter().getPrinterModel().getBrand().getBrandName()
                        : null,

                // modelName
                copy != null
                        && copy.getPrinter() != null
                        && copy.getPrinter().getPrinterModel() != null
                        ? copy.getPrinter().getPrinterModel().getModelName()
                        : null,

                // identificationOfPrinter
                copy != null
                        && copy.getPrinter() != null
                        ? copy.getPrinter().getIdentificationOfPrinter()
                        : null,

                copy != null ? copy.getNumOfBWCopy() : 0,
                copy != null ? copy.getCurrentNumOfBWCopy() : 0,
                copy != null ? copy.getNumOfColorCopy() : 0,
                copy != null ? copy.getCurrentNumOfColorCopy() : 0,

                copy != null ? copy.getBwPricePerCopy():0.1,
                copy != null ? copy.getColorPricePerCopy():0.2,
                copy != null ? copy.getRentPrice() : 0.0,

                // serialNumber
                copy != null
                        && copy.getPrinter() != null
                        ? copy.getPrinter().getSerialNumber()
                        : null
        );
    }
}
