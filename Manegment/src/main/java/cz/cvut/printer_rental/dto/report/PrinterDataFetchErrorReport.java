package cz.cvut.printer_rental.dto.report;

public record PrinterDataFetchErrorReport(String customerName, String printerIP, String report) implements ErrorReport {

    @Override
    public String getErrorMessage() {
        return String.format("Failed to fetch data from printer (%s) for customer %s: %s", printerIP, customerName, report);
    }
}
