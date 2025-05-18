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
    private static final String API_KEY = "XYZ"; // Match SecurityConfig key
//    TODO udelat config
    private static final String MAIL_API_URL = "http://localhost:8082/api/v1/mail/queue/send";
    private final RestTemplate restTemplate;
    private final InvoiceService invoiceService;
    private final InvoicePDFService invoicePDFService;

    @Autowired
    public MailQueueService(RestTemplate restTemplate, InvoiceService invoiceService, InvoicePDFService invoicePDFService) {
        this.restTemplate = restTemplate;
        this.invoiceService = invoiceService;
        this.invoicePDFService = invoicePDFService;
    }

    /*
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
    public void sendInvoiceToMailQueue(Invoice invoice) throws FileNotFoundException, MailServerConectionException {
        Objects.requireNonNull(invoice);
        MailInfoDTO dto = new MailInfoDTO(invoice);
        try {
            File pdfFile = invoicePDFService.getInvoicePdfFileByInvoiceID(invoice.getId());
            dto.setInvoiceFile(Files.readAllBytes(pdfFile.toPath()));
        } catch (Exception e) {
            logger.error("Failed to load invoice PDF for invoice ID {}: {}", invoice.getId(), e.getMessage());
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
