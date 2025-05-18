package cz.cvut.printer_rental.exception;

public class MailServerConectionException extends RuntimeException {
    public MailServerConectionException(String message) {
        super(message);
    }
}
