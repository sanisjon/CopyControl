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

    /**
     * Sends an email to the recipient specified in the provided {@link MailInfoDTO}.
     * Builds the email message using the {@link MessageBuilder}, attaches relevant
     * files if available, and delegates it to {@link JavaMailSender} for sending.
     *
     * @param mailInfoDTO an instance of {@link MailInfoDTO} containing the details
     *                    of the email such as recipient email address, invoice details,
     *                    and attached files.
     * @throws MessagingException if an error occurs during the email sending process.
     * @throws InvoiceFileFetchFailException if the required invoice file is missing
     *                                       or cannot be accessed.
     */
    public void sendEmail(MailInfoDTO mailInfoDTO) throws MessagingException,InvoiceFileFetchFailException  {
//        throw new RuntimeException("test");
        try {
            MimeMessage message = messageBuilder.buildEmailMessage(mailSender, mailInfoDTO);
            message.setFrom("rscopy.fakturace@gmail.com");
            mailSender.send(message);
        } catch (Exception e){
            throw e;
        }
    }
}
