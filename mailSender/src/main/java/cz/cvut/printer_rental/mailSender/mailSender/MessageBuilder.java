package cz.cvut.printer_rental.mailSender.mailSender;


import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.util.logging.Level;
import java.util.logging.Logger;
@Component
@SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
public class MessageBuilder {
    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(EmailSenderService.class);
    private static final String SUBJECT = "Fakturace tiskáren";
    private static final String INTRODUCTION = "<!DOCTYPE html><html lang='cs'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'><title>Oznámení o fakturaci</title><style>body { font-family: Arial, sans-serif; background-color: #f8f8f8; margin: 0; padding: 0; } .container { max-width: 600px; background: #ffffff; margin: 20px auto; padding: 20px; border-radius: 8px; box-shadow: 0px 0px 10px rgba(0, 0, 0, 0.1); } h1 { color: #333; text-align: center; } p { font-size: 16px; color: #555; } .footer { margin-top: 20px; font-size: 14px; color: #888; text-align: center; } .btn { display: block; width: 200px; text-align: center; margin: 20px auto; padding: 10px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; font-weight: bold; } .btn:hover { background-color: #0056b3; } .company-info { display: flex; flex-direction: row; margin-top: 30px; padding: 15px; background: #f8f8f8; border-top: 2px solid #007bff; font-size: 14px; color: #666; } .company-info img { margin-bottom: 10px; margin-right: 10px; } .company-info a { color: #007bff; text-decoration: none; font-weight: bold; } .company-info a:hover { text-decoration: underline; } .company { display: flex; flex-direction: column; } .company-row { display: flex; flex-direction: column; } .company-info p { font-size: 16px; margin: 3px 0; }</style></head><body><div class='container'><h1>Oznámení o fakturaci</h1><p>Vážený/á zákazníku,</p><p>zasíláme Vám fakturu za období <strong>[OBDOBÍ]</strong>. Pokud máte jakékoli dotazy, neváhejte nás kontaktovat.</p><a href='";
    private static final String END = " class='btn'>Zobrazit fakturu</a><div class='company-info'><div class='company'><p><strong>Firma s.r.o.</strong></p><p>Adresa 123, 110 00 Praha</p><p><a href='mailto:info@firma.cz'>info@firma.cz</a></p></div></div><p class='footer'>&copy; 2025 Firma s.r.o. Všechna práva vyhrazena.</p></div></body></html>";

    public MimeMessage buildEmailMessage ( JavaMailSender sender, MailInfoDTO mailInfo ) throws MessagingException {
        MimeMessage message = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);
        try {
            helper.addTo(mailInfo.getCustomerMail());
            helper.setSubject(SUBJECT);
            StringBuilder b= new StringBuilder().append(INTRODUCTION)
                    .append(mailInfo.getTimePeriod())
                    .append(END);
            helper.setText(b.toString(), true);
        } catch (MessagingException e) {
            logger.warn(mailInfo.getCustomerMail() + " is invalid email address");
        }
        return message;
    }
}
