package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.report.MailSendErrorReport;
import cz.cvut.printer_rental.dto.report.PrinterDataFetchErrorReport;
import cz.cvut.printer_rental.dto.request.ReportDTO;
import cz.cvut.printer_rental.model.Report;
import cz.cvut.printer_rental.service.CustomerService;
import cz.cvut.printer_rental.service.ReportService;
import org.aspectj.weaver.loadtime.Agent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/report")
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);
    private final ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ReportDTO>> getAllReports(){
        try {
            List<Report> reports = reportService.findAll();
            if (reports.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            List<ReportDTO> dtos = reports.stream().map(ReportDTO::new).toList();
            return ResponseEntity.ok(dtos);
        }catch (Exception e){
            logger.error(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/{id}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ReportDTO>> getReportByCustomerId(@PathVariable Integer id){
        try {
            List<Report> reports = reportService.getReportByCustomerId(id);
            if (reports.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            List<ReportDTO> dtos = reports.stream().map(ReportDTO::new).toList();
            return ResponseEntity.ok(dtos);
        }catch (Exception e){
            logger.error(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteById(@PathVariable Integer id) {
        try {
            Report report = reportService.findById(id);
            if (report == null) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            reportService.delete(report);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            logger.error(e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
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
