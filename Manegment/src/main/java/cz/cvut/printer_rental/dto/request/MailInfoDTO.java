package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.Invoice;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MailInfoDTO {
    private String customerMail;
    private String timePeriod;
    private Integer invoiceId;
    private Integer invoiceNumber;
    private byte[] invoiceFile = null;

    public MailInfoDTO(Invoice invoice) {
        this.invoiceId = invoice.getId();
        this.timePeriod = invoice.getQuarterYear().getTimePeriod();
        this.customerMail = invoice.getCustomer().getEmail();
        this.invoiceNumber = invoice.getInvoiceNumber();
    }
}



