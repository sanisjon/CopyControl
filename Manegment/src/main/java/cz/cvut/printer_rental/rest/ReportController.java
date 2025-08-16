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

    /**
     * Constructs a ReportController with the specified ReportService.
     *
     * @param reportService the service used for managing and handling reports
     */
    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }


    /**
     * Retrieves all available reports from the system and returns them as a list of {@code ReportDTO}.
     *
     * This method is restricted to users with the "ADMIN" role.
     * If no reports are found, a {@code HttpStatus.NO_CONTENT} is returned.
     * In case of any internal error, a {@code HttpStatus.INTERNAL_SERVER_ERROR} is returned.
     *
     * @return a {@code ResponseEntity} containing a list of {@code ReportDTO} objects if reports are found,
     *         {@code HttpStatus.NO_CONTENT} if no reports are available, or
     *         {@code HttpStatus.INTERNAL_SERVER_ERROR} in case of an error.
     */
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


    /**
     * Retrieves a list of reports associated with a specific customer identified by their ID.
     *
     * @param id the ID of the customer whose reports are to be retrieved
     * @return a {@link ResponseEntity} containing a list of {@link ReportDTO} objects if reports are found,
     *         {@link HttpStatus#NO_CONTENT} if no reports are found, or {@link HttpStatus#INTERNAL_SERVER_ERROR}
     *         in case of an error
     */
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

    /**
     * Deletes a report identified by its unique ID. This method can only be accessed
     * by users with the 'ADMIN' role. If the report with the given ID does not exist,
     * a response with a status of {@code HttpStatus.NO_CONTENT} is returned. In case of
     * successful deletion, an empty response with {@code HttpStatus.OK} is returned.
     * If an internal error occurs during the process, an
     * {@code HttpStatus.INTERNAL_SERVER_ERROR} is returned.
     *
     * @param id the unique identifier of the report to be deleted. It must be a valid, non-null integer.
     * @return a {@link ResponseEntity} instance with appropriate HTTP status codes:
     *         - {@code HttpStatus.NO_CONTENT} if the report does not exist.
     *         - {@code HttpStatus.OK} if the report was successfully deleted.
     *         - {@code HttpStatus.INTERNAL_SERVER_ERROR} if an unexpected error occurs.
     */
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

    /**
     * Accepts a mail send error report, logs the details of errors, and saves the report.
     *
     * @param report A {@link MailSendErrorReport} object containing details of mail send errors.
     *               Must not be null and must contain at least one error.
     * @return A {@link ResponseEntity} containing a message confirming receipt and logging of the report on success.
     *         Returns a bad request response if the report is null or contains no errors.
     */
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

    /**
     * Handles the submission of a report containing printer data fetch errors.
     *
     * @param report the {@link PrinterDataFetchErrorReport} containing details of the error to be logged and saved; must not be null or contain a blank error message
     * @return a {@link ResponseEntity} with HTTP status 200 (OK) if the report is received and processed successfully;
     *         HTTP status 400 (Bad Request) if the report is null or the error message is blank
     */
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
