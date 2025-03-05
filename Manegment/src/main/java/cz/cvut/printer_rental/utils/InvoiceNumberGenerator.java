package cz.cvut.printer_rental.utils;

import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.service.InvoiceService;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InvoiceNumberGenerator {
    private final InvoiceService invoiceService;

    @Autowired
    public InvoiceNumberGenerator(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }




    public Integer generateInvoiceNumber(Invoice invoice) {
        Invoice lastInvoice = findLastInvoiceNumber();
        // Case NO Invoice has any number
        if (lastInvoice == null) {
            int year = invoice.getQuarterYear().getCurrentYear() - 2000;
            int serialNumberOfInvoice = 1;
            return (year*10000)+serialNumberOfInvoice;
        // Case Invoice withs SerialNumber exist
        // need for validate that the last invoice is not in different year
        }else{
            if (lastInvoice.getQuarterYear().getCurrentYear() == invoice.getQuarterYear().getCurrentYear()) {
                return lastInvoice.getInvoiceNumber()+1;
            }else{
                return ((invoice.getQuarterYear().getCurrentYear()-2000)*10000)+1;
            }
        }
    }

    public Invoice findLastInvoiceNumber(){
        Optional<Invoice> invoice = invoiceService.findInvoiceWithHighestInvoiceNumber();
        if(invoice.isPresent()){
            System.out.println("Invoice number: " + invoice.get().getInvoiceNumber());
            return invoice.get();
        }else {
            System.out.println("Invoice number: " + invoice);
            return null;
        }
    }
}
