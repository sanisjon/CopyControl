package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.config.MailSendErrorReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @PostMapping("/mail")
    public ResponseEntity<String> receiveReport(@RequestBody MailSendErrorReport report) {
        if (report == null || report.getErrors().isEmpty()) {
            logger.warn("Received empty or null report.");
            return ResponseEntity.badRequest().body("Invalid report received.");
        }

        logger.info("Received Mail Send Error Report with {} errors.", report.getErrors().size());
        report.getErrors().forEach(error ->
                logger.error("Failed Invoice ID: {}, Reason: {}", error.getInvoiceId(), error.getErrorMessage())
        );

        return ResponseEntity.ok("Report received and logged.");
    }
}
