package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dao.BaseDao;
import cz.cvut.printer_rental.dao.InvoiceDao;
import cz.cvut.printer_rental.exception.InvalidInvoiceException;
import cz.cvut.printer_rental.model.Invoice;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Optional;

@Service
public class InvoicePDFService  {
    private static final Logger logger = LoggerFactory.getLogger(InvoicePDFService.class);
    private static final String FILE_DIR = "C:\\IdeaProjects\\Copy_Control\\InvoiceOutput\\";

    private static final String INVOICE_DIR = "C:\\IdeaProjects\\Copy_Control\\InvoiceOutput";
    private final InvoiceService invoiceService;

    @Autowired
    public InvoicePDFService(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    public File getInvoicePdfFileByInvoiceID(Integer invoiceId) throws Exception{
        System.out.println("getInvoicePdfFileByInvoiceID: " + invoiceId);
        Invoice invoice = invoiceService.findById(invoiceId);
        System.out.println(invoice);
        if(invoice.getInvoiceNumber() == null) {
            throw new InvalidInvoiceException("Invoice has no invoice number "+invoice.getId());
        }else{
            File file = new File(FILE_DIR + "Invoice_"+ invoice.getInvoiceNumber() + ".pdf");
            logger.info("Trying to fetch file from path: {}", file.getAbsolutePath());
            if (!file.exists() || !file.getName().endsWith(".pdf")) {
                logger.error("File not found: {}", file.getAbsolutePath());
                throw new FileNotFoundException("File not found: " + file.getAbsolutePath());
            }
            return file;
        }
    }



}
