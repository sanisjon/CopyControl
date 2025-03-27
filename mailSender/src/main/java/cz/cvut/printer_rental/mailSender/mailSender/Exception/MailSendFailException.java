package cz.cvut.printer_rental.mailSender.mailSender.Exception;

public class MailSendFailException extends RuntimeException {
    public MailSendFailException(String message) {
        super(message);
    }
}
