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




    /**
     * Generates the next invoice number for the provided invoice. If there are existing invoices for the
     * specified year, the next invoice number is incremented from the highest existing invoice number.
     * If no invoices exist for the year, it generates the first invoice number for that year.
     *
     * @param invoice the {@code Invoice} object for which the invoice number is to be generated
     * @return the generated invoice number as an {@code Integer}
     */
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
