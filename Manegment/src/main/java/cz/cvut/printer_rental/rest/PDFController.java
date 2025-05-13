package cz.cvut.printer_rental.rest;


import cz.cvut.printer_rental.service.InvoicePDFService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/api/v1/pdf")
public class PDFController {
    private static final Logger logger = LoggerFactory.getLogger(PDFController.class);
    private final InvoicePDFService invoicePDFService;
    @Autowired
    public PDFController(InvoicePDFService invoicePDFService) {

        this.invoicePDFService = invoicePDFService;
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getInvoicePDFByInvoiceID(@PathVariable Integer id) {
        try {
            File file = invoicePDFService.getInvoicePdfFileByInvoiceID(id);

            if (file == null || !file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Invoice is not closed yet, there for it is not available to download.");
            }

            FileSystemResource resource = new FileSystemResource(file);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + file.getName());

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Fetching PDF error.");
        }
    }

}

