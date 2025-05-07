package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.report.PrinterDataFetchErrorReport;
import cz.cvut.printer_rental.service.CustomerService;
import cz.cvut.printer_rental.service.ReportService;
import org.aspectj.weaver.loadtime.Agent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
    private final ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/mail")
    public ResponseEntity<String> mailReport(@RequestBody MailSendErrorReport report) {
        if (report == null || report.errors().isEmpty()) {
            logger.warn("Received empty or null report.");
            return ResponseEntity.badRequest().body("Invalid report received.");
        }

        logger.warn("Received Mail Send Error Report with {} errors.", report.errors().size());
        report.errors().forEach(error ->
                logger.error("Failed Invoice: {}, Reason: {}", error.invoiceNumber(), error.errorMessage())
        );
        reportService.saveErrorReport(report);
        return ResponseEntity.ok("Report received and logged.");
    }

    @PostMapping("/agent")
    public ResponseEntity<Void> agentReport(@RequestBody PrinterDataFetchErrorReport report) {
        if (report == null || report.getErrorMessage().isBlank()) {
            logger.warn("Received null or empty printer data fetch error report.");
            return ResponseEntity.badRequest().build();
        }

        logger.warn("Received Printer Data Fetch Error Report.");
        logger.error(report.getErrorMessage());

        reportService.saveErrorReport(report);
        return ResponseEntity.ok().build();
    }

}
