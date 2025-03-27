package cz.cvut.printer_rental.mailSender.mailSender.Exception;

public class InvoiceFileFetchFailException extends RuntimeException {
    public InvoiceFileFetchFailException(String message) {
        super(message);
    }
}
