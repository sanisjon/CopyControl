package cz.cvut.printer_rental.config;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class MailSendErrorReport {
    private final List<MailSendError> errors;

    @Getter
    @AllArgsConstructor
    public static class MailSendError {
        private final Integer invoiceId;
        private final String customerMail;
        private final String errorMessage;
    }
}