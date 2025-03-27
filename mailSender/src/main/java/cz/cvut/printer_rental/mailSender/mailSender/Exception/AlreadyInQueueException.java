package cz.cvut.printer_rental.mailSender.mailSender.Exception;

public class AlreadyInQueueException extends RuntimeException {
    public AlreadyInQueueException(String message) {
        super(message);
    }
}
