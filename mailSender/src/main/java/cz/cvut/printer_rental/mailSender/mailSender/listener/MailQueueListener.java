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

    /****
     * Zpracovava pomoci QueuseService DTO a pokousi se
     * je odeslat, pokud se tak nepodari na nekolikaty
     * pokus bude odeslana rasponse s kvalitativnimy parametry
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
