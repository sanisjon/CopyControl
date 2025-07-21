package cz.cvut.printer_rental.mailSender.mailSender.listener;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.Exception.InvoiceFileFetchFailException;
import cz.cvut.printer_rental.mailSender.mailSender.components.MailSendErrorReportBuilder;
import cz.cvut.printer_rental.mailSender.mailSender.service.EmailSenderService;
import cz.cvut.printer_rental.mailSender.mailSender.service.QueueService;
import cz.cvut.printer_rental.mailSender.mailSender.service.ReportSenderService;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class MailQueueListener implements EventListener {
    private static final Logger logger = LoggerFactory.getLogger(MailQueueListener.class);
    private final QueueService QueueService;
    private final EmailSenderService emailSenderService;
    private final ReportSenderService reportSenderService;

    @Autowired
    public MailQueueListener(@Lazy QueueService mailQueueService, EmailSenderService emailSenderService, ReportSenderService reportSenderService) {
        this.QueueService = mailQueueService;
        this.emailSenderService = emailSenderService;
        this.reportSenderService = reportSenderService;
    }


    /**
     * Processes and sends emails from the mail queue.
     * <p>
     * This method continuously retrieves email information from the {@code QueueService}
     * until the queue is empty. For each email to be sent, it attempts to deliver it using
     * the {@code EmailSenderService}. If an exception occurs, the method retries up to
     * two additional attempts before marking the email as failed.
     * </p>
     * <p>
     * Errors encountered during email sending are recorded using the
     * {@code MailSendErrorReportBuilder}. At the end of the processing, if any errors are
     * present in the generated {@code MailSendErrorReport}, the report is sent via the
     * {@code ReportSenderService}.
     * </p>
     * <p>
     * The method ensures that all emails in the queue are either sent or registered
     * as failed with detailed information, and logs the result of the process.
     * </p>
     *
     * Error handling includes:
     * <ul>
     *   <li>Retrying email sending up to three times for specific exceptions.</li>
     *   <li>Logging failures for errors that persist after retries.</li>
     *   <li>Recording errors in a report for further analysis.</li>
     * </ul>
     *
     * Logs:
     * <ul>
     *   <li>Success messages when all emails are sent successfully.</li>
     *   <li>Error messages for individual email send failures and report-sending failures.</li>
     * </ul>
     */
    @Override
    public void update() {
        MailInfoDTO dto;
        MailSendErrorReportBuilder reportBuilder = new MailSendErrorReportBuilder();

        while ((dto = QueueService.pop()) != null) {
            int sendTryCounter = 0;
            while (true) {
                try {
                    emailSenderService.sendEmail(dto);
                    break;
                }catch (MessagingException | InvoiceFileFetchFailException e){
                    if (sendTryCounter++ > 2) {
                        logger.error("Mail send failed multiple times for invoice id:{}", dto.getInvoiceId());
                        reportBuilder.addError(dto, e.getMessage());
                        break;
                    }
                }catch (Exception e){
                    logger.error("Send email failed due to: {}", e.getMessage());
                    reportBuilder.addError(dto, e.getMessage());
                    break;
                }
            }
        }
        MailSendErrorReport report = reportBuilder.build();
        if (!report.errors().isEmpty()) {
            reportSenderService.sendReport(report);
        }

        logger.info("All mails have been sent");
    }

}
