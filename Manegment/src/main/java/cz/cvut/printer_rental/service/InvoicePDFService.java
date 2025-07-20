package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.config.OutputDirectoryConfig;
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
    private final String FILE_DIR;
    private final OutputDirectoryConfig outputDirectoryConfig;
    private final InvoiceService invoiceService;

    @Autowired
    public InvoicePDFService(OutputDirectoryConfig outputDirectoryConfig, InvoiceService invoiceService) {
        this.outputDirectoryConfig = outputDirectoryConfig;
        this.invoiceService = invoiceService;
        FILE_DIR = outputDirectoryConfig.getOutputDir();
    }

    /**
     * Retrieves the PDF file associated with the given invoice ID.
     *
     * @param invoiceId the ID of the invoice for which the PDF file is to be retrieved
     * @return the PDF file corresponding to the given invoice ID
     * @throws InvalidInvoiceException if the invoice has no associated invoice number
     * @throws FileNotFoundException if the PDF file does not exist or is not a valid PDF file
     * @throws Exception if any other unexpected error occurs
     */
    public File getInvoicePdfFileByInvoiceID(Integer invoiceId) throws Exception{
        Invoice invoice = invoiceService.findById(invoiceId);
        if(invoice.getInvoiceNumber() == null) {
            throw new InvalidInvoiceException("Invoice has no invoice number "+invoice.getId());
        }else{
            File file = new File(FILE_DIR + "\\Invoice_"+ invoice.getInvoiceNumber() + ".pdf");
            if (!file.exists() || !file.getName().endsWith(".pdf")) {
                logger.error("File not found: {}", file.getAbsolutePath());
                throw new FileNotFoundException("File not found: " + file.getAbsolutePath());
            }
            return file;
        }
    }



}
