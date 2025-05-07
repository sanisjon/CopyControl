package cz.cvut.printer_rental.mailSender.mailSender.components;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.request.MailInfoDTO;

import java.util.ArrayList;
import java.util.List;

public class MailSendErrorReportBuilder {
    private final List<MailSendErrorReport.MailSendError> errors = new ArrayList<>();

    public void addError(MailInfoDTO mailInfoDTO, String errorMessage) {
        errors.add(new MailSendErrorReport.MailSendError(mailInfoDTO.getInvoiceNumber(), mailInfoDTO.getCustomerMail(), errorMessage));
    }

    public MailSendErrorReport build() {
        return new MailSendErrorReport(errors);
    }
}