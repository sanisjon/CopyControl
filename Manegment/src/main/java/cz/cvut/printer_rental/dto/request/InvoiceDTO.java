package cz.cvut.printer_rental.dto.request;

import cz.cvut.printer_rental.model.Invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceDTO(
        Integer id,
        boolean actual,
        Integer invoiceNumber,
        LocalDateTime dateOfCreation,
        Boolean isPaid,
        BigDecimal totalPrice,
        String quarterYear,
        String customer,
        boolean sent

) {
    public InvoiceDTO(Invoice invoice) {
        this(
                invoice.getId(),
                invoice.isActual(),
                invoice.getInvoiceNumber(),
                invoice.getDateOfCreation(),
                invoice.getIsPaid(),
                invoice.getTotalPrice(),
                invoice.getQuarterYear() != null ? invoice.getQuarterYear().getTimePeriod() : null,
                invoice.getCustomer() != null ? invoice.getCustomer().getName() : "",
                invoice.isSent()
        );
    }
}