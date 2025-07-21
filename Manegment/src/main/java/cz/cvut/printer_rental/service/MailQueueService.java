package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.exception.MailServerConectionException;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.model.QuarterYear;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.ssl.SslProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.rmi.ServerError;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MailQueueService {
    private static final Logger logger = LoggerFactory.getLogger(MailQueueService.class);
//    private static final String API_KEY = "XYZ"; // Match SecurityConfig key
//    private static final String MAIL_API_URL = "http://localhost:8082/api/v1/mail/queue/send";

    @Value("${mail.api.key}")
    private String API_KEY;

    @Value("${mail.api.url}")
    private String MAIL_API_URL;

    private final RestTemplate restTemplate;
    private final InvoiceService invoiceService;
    private final InvoicePDFService invoicePDFService;

    @Autowired
    public MailQueueService(RestTemplate restTemplate, InvoiceService invoiceService, InvoicePDFService invoicePDFService) {
        this.restTemplate = restTemplate;
        this.invoiceService = invoiceService;
        this.invoicePDFService = invoicePDFService;
    }

    /**
     * Sends a list of invoices to the mail queue by converting them into {@link MailInfoDTO}
     * objects and transmitting them to a mail sender endpoint. Each invoice is processed
     * to generate its associated PDF, which is included in the transmitted data.
     * Authenticate with the mail-sender API key.
     *
     * @param invoiceList a list of {@link Invoice} objects to be sent to the mail queue.
     *                    Each invoice is converted to a {@link MailInfoDTO}, and the
     *                    associated PDF file is attached for each.
     * @throws FileNotFoundException if the PDF file of any invoice cannot be found.
     * @throws MailServerConectionException if there is a failure in communicating with
     *                                      the mail server.
     */ /*
    * Send MailInfoDTOs to mailSender endpoint MAIL_API_URL
    * Authenticate with apiKey API_KEY
    */
    public void sendInvoiceToMailQueue(List<Invoice> invoiceList) throws FileNotFoundException, MailServerConectionException {
//        DTOs
        List<MailInfoDTO> DTOs = invoiceList.stream().map(invoice -> {
            MailInfoDTO dto = new MailInfoDTO(invoice);
            try {
                File pdfFile = invoicePDFService.getInvoicePdfFileByInvoiceID(invoice.getId());
                dto.setInvoiceFile(Files.readAllBytes(pdfFile.toPath()));
            } catch (Exception e) {
                logger.error("Failed to load invoice PDF for invoice ID {}: {}", invoice.getId(), e.getMessage());
            }
            return dto;
        }).collect(Collectors.toList());

        // Set API Key in Headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("MAIL-API-KEY", API_KEY);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

//        SEND
        try {

            HttpEntity<List<MailInfoDTO>> request = new HttpEntity<>(DTOs, headers);
            ResponseEntity<String> response = restTemplate.exchange(MAIL_API_URL, HttpMethod.POST, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Mail information successfully sent: {}", response.getBody());
            } else {
                logger.error("Failed to send mail information: {}", response.getBody());
                throw new MailServerConectionException("Failed to send mail information: "+ response.getBody().toString());
            }
        }catch (Exception e) {
            logger.error("Queue push request failed: {}", e.getMessage());
            throw new RuntimeException("Queue push request failed: " + e.getMessage());
        }
    }
    /**
     * Sends the invoice information, including the PDF representation of the invoice, to the mail queue
     * for further processing and delivery.
     * <p>
     * This method retrieves the PDF representation of the invoice from a specified service and attaches
     * it to a mail information data transfer object (DTO). The DTO is then sent to the mail queue by invoking
     * an external mail API service. Headers, including the required API key, are set during the request.
     * If the PDF file generation fails or the mail API service is unavailable, appropriate exceptions are thrown.
     *
     * @param invoice the {@link Invoice} object containing the invoice details to be sent to the mail queue; must not be null.
     * @throws FileNotFoundException if the invoice's PDF file cannot be generated or accessed.
     * @throws MailServerConectionException if the mail API service fails to process the request or returns an error response.
     * @throws RuntimeException if an unexpected issue occurs while sending the mail information to the mail queue.
     */
    public void sendInvoiceToMailQueue(Invoice invoice) throws FileNotFoundException, MailServerConectionException {
        Objects.requireNonNull(invoice);
        MailInfoDTO dto = new MailInfoDTO(invoice);
        try {
            File pdfFile = invoicePDFService.getInvoicePdfFileByInvoiceID(invoice.getId());
            dto.setInvoiceFile(Files.readAllBytes(pdfFile.toPath()));
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new FileNotFoundException(
                    String.format("Failed to load invoice PDF for invoice %s", invoice.getInvoiceNumber())
            );
        }

        // Set API Key in Headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("MAIL-API-KEY", API_KEY);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        // SEND
        try {
            HttpEntity<List<MailInfoDTO>> request = new HttpEntity<>(List.of(dto), headers);
            ResponseEntity<String> response = restTemplate.exchange(MAIL_API_URL, HttpMethod.POST, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Mail information successfully sent: {}", response.getBody());
            } else {
                logger.error("Failed to send mail information: {}", response.getBody());
                throw new MailServerConectionException("Failed to send mail information: " + response.getBody());
            }
        } catch (Exception e) {
            logger.error("Queue push request failed: {}", e.getMessage());
            throw new RuntimeException("Queue push request failed: " + e.getMessage());
        }
    }

    /**
     * Sends invoices associated with a given quarter year ID to the mail queue.
     *
     * @param quarterYearId the unique identifier of the quarter year for which invoices
     *                      must be retrieved and sent to the mail queue. It should not be null.
     */
    public void sendInvoicesToMailQueueByQuarterYearId(Integer quarterYearId) {
        List<Invoice> invoices = invoiceService.findInvoicesByQuarterYearId(quarterYearId);
        try {
            Objects.requireNonNull(invoices);
            sendInvoiceToMailQueue(invoices);
        }catch (NullPointerException | FileNotFoundException e) {
            logger.error("Failed to send mail information. Can Not find any invoices by quarter year id: {}", quarterYearId);
        }

    }
}
