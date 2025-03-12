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
    private static final String FILE_DIR = "C:\\IdeaProjects\\Copy_Control\\InvoiceOutput\\";
    private final InvoiceService invoiceService;
    private final InvoicePDFService invoicePDFService;
    @Autowired
    public PDFController(InvoiceService invoiceService, InvoicePDFService invoicePDFService) {

        this.invoiceService = invoiceService;
        this.invoicePDFService = invoicePDFService;
    }

    @GetMapping(value = "/{id}",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FileSystemResource> getInvoicePDFByInvoiceID(@PathVariable Integer id) throws Exception {

            File file = invoicePDFService.getInvoicePdfFileByInvoiceID(id);
            FileSystemResource resource = new FileSystemResource(file);
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + file.getName());

            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .contentType(org.springframework.http.MediaType.APPLICATION_PDF)
                    .body(resource);
    }
}

