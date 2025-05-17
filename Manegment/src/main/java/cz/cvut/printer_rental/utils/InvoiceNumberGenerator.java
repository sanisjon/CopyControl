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




    /*public Integer generateInvoiceNumber(Invoice invoice) {
        Optional<Invoice> lastInvoice = invoiceService.findInvoiceWithHighestInvoiceNumber();
        // Case Invoice withs SerialNumber exist
        // need for validate that the last invoice is not in different year
        if(lastInvoice.isPresent()){
            if (lastInvoice.get().getQuarterYear().getCurrentYear() == invoice.getQuarterYear().getCurrentYear()) {
                return lastInvoice.get().getInvoiceNumber()+1;
            }else{
                return ((invoice.getQuarterYear().getCurrentYear()-2000)*10000)+1;
            }
        // Case NO Invoice has any number
        }else{
            int year = invoice.getQuarterYear().getCurrentYear() - 2000;
            int serialNumberOfInvoice = 1;
            return (year*10000)+serialNumberOfInvoice;
        }
    }*/
    public Integer generateInvoiceNumber(Invoice invoice) {
        int currentYear = invoice.getQuarterYear().getCurrentYear();

        Optional<Invoice> lastInvoice = invoiceService.findInvoiceWithHighestInvoiceNumberForYear(currentYear);
        System.out.println(lastInvoice);

        if (lastInvoice.isPresent()) {
            if (lastInvoice.get().getInvoiceNumber()!=null) {
                return lastInvoice.get().getInvoiceNumber() + 1;
            }else{
                return (currentYear - 2000) * 10000 + 1;
            }
        } else {
            return (currentYear - 2000) * 10000 + 1;
        }
    }

}
