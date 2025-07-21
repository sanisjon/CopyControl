package cz.cvut.printer_rental.mailSender.mailSender.service;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ReportSenderService {
    private static final Logger logger = LoggerFactory.getLogger(ReportSenderService.class);
//    private static final String REPORT_ENDPOINT = "http://localhost:8080/api/v1/report/mail";
    private final RestTemplate restTemplate;
    private final String REPORT_ENDPOINT;

    @Autowired
    public ReportSenderService(RestTemplate restTemplate,  @Value("${report.endpoint}") String reportEndpoint) {
        this.restTemplate = restTemplate;
        this.REPORT_ENDPOINT = reportEndpoint;
    }

    /**
     * Sends a report containing mail sending errors to a specified endpoint.
     * If the provided report does not contain any errors, the method returns immediately.
     * This method constructs an HTTP POST request with the provided report as the JSON payload
     * and sends it to the configured endpoint. Logs the outcome of the request and handles
     * exceptions accordingly.
     *
     * @param report the {@link MailSendErrorReport} containing details of the mail sending
     *               errors to be reported. Must not be null.
     */
    public void sendReport(MailSendErrorReport report) {
        if (report.errors().isEmpty()) {
            return;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<MailSendErrorReport> request = new HttpEntity<>(report, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(REPORT_ENDPOINT, HttpMethod.POST, request, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Report successfully sent to {}", REPORT_ENDPOINT);
            } else {
                logger.error("Failed to send report: {}", response.getBody());
            }
        } catch (Exception e) {
            logger.error("Error sending report: {}", e.getMessage());
        }
    }
}
