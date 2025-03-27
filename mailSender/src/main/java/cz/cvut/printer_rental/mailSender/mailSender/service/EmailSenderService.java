package cz.cvut.printer_rental.mailSender.mailSender.service;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.Exception.InvoiceFileFetchFailException;
import cz.cvut.printer_rental.mailSender.mailSender.Exception.MailSendFailException;
import cz.cvut.printer_rental.mailSender.mailSender.components.MessageBuilder;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailSenderService {
    private static final Logger logger = LoggerFactory.getLogger(EmailSenderService.class);
    private final JavaMailSender mailSender;
    private final MessageBuilder messageBuilder;

    @Autowired
    public EmailSenderService(JavaMailSender mailSender, MessageBuilder messageBuilder) {
        this.mailSender = mailSender;
        this.messageBuilder = messageBuilder;
    }

    public void sendEmail(MailInfoDTO mailInfoDTO) throws MessagingException {
        try {
            MimeMessage message = messageBuilder.buildEmailMessage(mailSender, mailInfoDTO);
            message.setFrom("rscopy.fakturace@gmail.com");
            mailSender.send(message);
        }catch (MessagingException | InvoiceFileFetchFailException e1){
            throw e1;
        } catch (Exception e) {
            logger.error("Send email failed due to: {}", e.getMessage());
            throw e;
        }
    }
}
