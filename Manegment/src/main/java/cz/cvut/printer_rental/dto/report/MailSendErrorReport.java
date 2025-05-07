package cz.cvut.printer_rental.dto.report;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

public record MailSendErrorReport(List<MailSendError> errors) implements ErrorReport {
    @Override
    public String getErrorMessage() {
        return errors.stream()
                .map(error -> String.format("Invoice ID %d failed to send to %s: %s",
                        error.invoiceNumber(), error.customerMail(), error.errorMessage()))
                .collect(Collectors.joining("; "));
    }

    public record MailSendError(Integer invoiceNumber, String customerMail, String errorMessage) {
    }
}