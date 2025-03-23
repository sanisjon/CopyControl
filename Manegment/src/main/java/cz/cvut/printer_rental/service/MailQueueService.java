package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.model.Invoice;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MailQueueService {
    private static final Logger logger = LoggerFactory.getLogger(MailQueueService.class);
    private static final String API_KEY = "XYZ"; // Match SecurityConfig key
    private static final String MAIL_API_URL = "http://localhost:8082/api/v1/queue/send";
    private final RestTemplate restTemplate;

    @Autowired
    public MailQueueService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void sendInvoiceToMailQueue(List<Invoice> invoiceList) {
        List<MailInfoDTO> dtos = invoiceList.stream().map(MailInfoDTO::new).collect(Collectors.toList());

        // Set API Key in Headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("MAIL-API-KEY", API_KEY);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        System.out.println("Send invoice to mail queue \\n");
        for (MailInfoDTO dto : dtos) {
            System.out.println(dto.toString());
        }

        HttpEntity<List<MailInfoDTO>> request = new HttpEntity<>(dtos, headers);
        ResponseEntity<String> response = restTemplate.exchange(MAIL_API_URL, HttpMethod.POST, request, String.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            logger.info("Mail information successfully sent: {}", response.getBody());
        } else {
            logger.error("Failed to send mail information: {}", response.getBody());
        }
    }
}
