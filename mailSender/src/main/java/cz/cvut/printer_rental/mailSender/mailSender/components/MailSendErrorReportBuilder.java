package cz.cvut.printer_rental.mailSender.mailSender.components;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.request.MailInfoDTO;

import java.util.ArrayList;
import java.util.List;

public class MailSendErrorReportBuilder {
    private final List<MailSendErrorReport.MailSendError> errors = new ArrayList<>();

    /**
     * Adds an error entry to the list of errors for email sending.
     * This method creates a new instance of {@link MailSendErrorReport.MailSendError}
     * using details from the provided {@link MailInfoDTO} and the error message,
     * and adds it to the internal list of errors.
     *
     * @param mailInfoDTO   an instance of {@link MailInfoDTO} containing information
     *                      about the email (e.g., invoice number and customer email)
     *                      associated with the error
     * @param errorMessage  a brief description of the error that occurred
     */
    public void addError(MailInfoDTO mailInfoDTO, String errorMessage) {
        errors.add(new MailSendErrorReport.MailSendError(mailInfoDTO.getInvoiceNumber(), mailInfoDTO.getCustomerMail(), errorMessage));
    }

    /**
     * Constructs and returns a {@link MailSendErrorReport} object containing the list of recorded mail sending errors.
     *
     * @return a {@link MailSendErrorReport} instance populated with the collected mail sending errors.
     */
    public MailSendErrorReport build() {
        return new MailSendErrorReport(errors);
    }
}