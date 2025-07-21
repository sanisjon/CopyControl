package cz.cvut.printer_rental.mailSender.mailSender.components;


import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.Exception.InvoiceFileFetchFailException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * The {@code MessageBuilder} class is responsible for constructing and
 * configuring email messages using provided sender and email information.
 * This class leverages a JavaMailSender instance and a MailInfoDTO object
 * to build a MimeMessage that can be sent via email.
 *
 * Fields:
 * - {@code logger}: A logging utility to record relevant debug or error information.
 * - {@code SUBJECT}: The subject line of the email message.
 * - {@code INTRODUCTION}: The introductory part or body of the email.
 * - {@code END}: The closing part or signature of the email.
 */
@Component
@SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
public class MessageBuilder {
    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(MessageBuilder.class);

    private static final String SUBJECT = "Fakturace tiskáren";
    private static final String INTRODUCTION = "<!DOCTYPE html><html lang='cs'><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'><title>Oznámení o fakturaci</title><style>body { font-family: Arial, sans-serif; background-color: #f8f8f8; margin: 0; padding: 0; } .container { max-width: 600px; background: #ffffff; margin: 20px auto; padding: 20px; border-radius: 8px; box-shadow: 0px 0px 10px rgba(0, 0, 0, 0.1); } h1 { color: #333; text-align: center; } p { font-size: 16px; color: #555; } .footer { margin-top: 20px; font-size: 14px; color: #888; text-align: center; } .btn { display: block; width: 200px; text-align: center; margin: 20px auto; padding: 10px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; font-weight: bold; } .btn:hover { background-color: #0056b3; } .company-info { display: flex; flex-direction: row; margin-top: 30px; padding: 15px; background: #f8f8f8; border-top: 2px solid #007bff; font-size: 14px; color: #666; } .company-info img { margin-bottom: 10px; margin-right: 10px; } .company-info a { color: #007bff; text-decoration: none; font-weight: bold; } .company-info a:hover { text-decoration: underline; } .company { display: flex; flex-direction: column; } .company-row { display: flex; flex-direction: column; } .company-info p { font-size: 16px; margin: 3px 0; }</style></head><body><div class='container'><h1>Oznámení o fakturaci</h1><p>Vážený/á zákazníku,</p><p>zasíláme Vám fakturu za období <strong>";
    private static final String END = "</strong>. Faktura je přiložena v příloze tohoto e-mailu.</p><p>V případě jakýchkoliv dotazů nás neváhejte kontaktovat.</p><div class=\"company-info\"><img src=\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFoAAAA9CAMAAAAah47SAAAAGXRFWHRTb2Z0d2FyZQBBZG9iZSBJbWFnZVJlYWR5ccllPAAAAyJpVFh0WE1MOmNvbS5hZG9iZS54bXAAAAAAADw/eHBhY2tldCBiZWdpbj0i77u/IiBpZD0iVzVNME1wQ2VoaUh6cmVTek5UY3prYzlkIj8+IDx4OnhtcG1ldGEgeG1sbnM6eD0iYWRvYmU6bnM6bWV0YS8iIHg6eG1wdGs9IkFkb2JlIFhNUCBDb3JlIDUuMy1jMDExIDY2LjE0NTY2MSwgMjAxMi8wMi8wNi0xNDo1NjoyNyAgICAgICAgIj4gPHJkZjpSREYgeG1sbnM6cmRmPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5LzAyLzIyLXJkZi1zeW50YXgtbnMjIj4gPHJkZjpEZXNjcmlwdGlvbiByZGY6YWJvdXQ9IiIgeG1sbnM6eG1wPSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvIiB4bWxuczp4bXBNTT0iaHR0cDovL25zLmFkb2JlLmNvbS94YXAvMS4wL21tLyIgeG1sbnM6c3RSZWY9Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9zVHlwZS9SZXNvdXJjZVJlZiMiIHhtcDpDcmVhdG9yVG9vbD0iQWRvYmUgUGhvdG9zaG9wIENTNiAoV2luZG93cykiIHhtcE1NOkluc3RhbmNlSUQ9InhtcC5paWQ6MDAwNEZGQ0VGMURGMTFFNEIxN0Y4QjE3RkY1QkI0NUYiIHhtcE1NOkRvY3VtZW50SUQ9InhtcC5kaWQ6MDAwNEZGQ0ZGMURGMTFFNEIxN0Y4QjE3RkY1QkI0NUYiPiA8eG1wTU06RGVyaXZlZEZyb20gc3RSZWY6aW5zdGFuY2VJRD0ieG1wLmlpZDowMDA0RkZDQ0YxREYxMUU0QjE3RjhCMTdGRjVCQjQ1RiIgc3RSZWY6ZG9jdW1lbnRJRD0ieG1wLmRpZDowMDA0RkZDREYxREYxMUU0QjE3RjhCMTdGRjVCQjQ1RiIvPiA8L3JkZjpEZXNjcmlwdGlvbj4gPC9yZGY6UkRGPiA8L3g6eG1wbWV0YT4gPD94cGFja2V0IGVuZD0iciI/PjdzxTQAAAMAUExURWV7rF5zrKmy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\" alt=\"Logo společnosti\"><div class=\"company\"><p><strong>R.S COPY</strong></p><div class=\"company-row\"><p>Tel: 608 765 422    Web: <a href=\"www.rscopy.cz\">www.rscopy.cz</a></p><p>Email: <a href=\"mailto:rscopy@centrum.cz\">rscopy@centrum.cz</a> IČO: 45303207</p></div></div></div></div></body></html>";


    /**
     * Builds a MIME email message using the provided {@link JavaMailSender}
     * and {@link MailInfoDTO}, attaching invoice files if available,
     * and preparing the email body and subject. Throws exceptions in
     * cases of invalid inputs or missing attachments.
     *
     * @param sender the {@link JavaMailSender} instance used to create and configure the MIME message.
     * @param mailInfo an instance of {@link MailInfoDTO} containing email details such as recipient address,
     *                 invoice file, time period, and invoice ID for the message.
     * @return a configured {@link MimeMessage} ready to be sent via the {@link JavaMailSender}.
     * @throws MessagingException if an error occurs during the creation or configuration of the email message.
     * @throws InvoiceFileFetchFailException if the invoice file is missing or fails to load.
     */
    public MimeMessage buildEmailMessage (JavaMailSender sender, MailInfoDTO mailInfo ) throws MessagingException , InvoiceFileFetchFailException {
        MimeMessage message = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        try {
            helper.addTo(mailInfo.getCustomerMail());
            helper.setSubject(SUBJECT);
            String EmailHTMLString = INTRODUCTION + mailInfo.getTimePeriod() + END;
            helper.setText(EmailHTMLString, true);

//            FILE ATTACHMENT
            byte[] fileBytes = mailInfo.getInvoiceFile();
            if(fileBytes != null){
                ByteArrayResource byteArrayResource = new ByteArrayResource(fileBytes);
                helper.addAttachment("faktura_"+mailInfo.getTimePeriod()+".pdf", byteArrayResource);
            }else{
                logger.error("File not found for invoice id:{}", mailInfo.getInvoiceId());
                throw new InvoiceFileFetchFailException("File not found for invoice id:"+ mailInfo.getInvoiceId());
            }
//            touch PDF
       /*     byte[] fileBytes = fileService.getFileByInvoiceId(mailInfo.getInvoiceId());
            if (fileBytes != null) {
                System.out.println("File fetch completed");
                ByteArrayResource byteArrayResource = new ByteArrayResource(fileBytes);
                helper.addAttachment("faktura_"+mailInfo.getTimePeriod()+".pdf", byteArrayResource);
            }else{
                logger.error("File not found for invoice id:{}", mailInfo.getInvoiceId());
                throw new InvoiceFileFetchFailException("File not found for invoice id:"+ mailInfo.getInvoiceId());
            }*/

        } catch (MessagingException e) {
            logger.warn("{} is invalid email address", mailInfo.getCustomerMail());
            throw e;
        }catch (Exception e){
            throw e;
        }
        return message;
    }
}
