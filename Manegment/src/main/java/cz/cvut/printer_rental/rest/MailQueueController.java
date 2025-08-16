package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.exception.MailServerConectionException;
import cz.cvut.printer_rental.model.Invoice;
import cz.cvut.printer_rental.rest.handler.ErrorInfo;
import cz.cvut.printer_rental.service.InvoiceService;
import cz.cvut.printer_rental.service.MailQueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.FileNotFoundException;
import java.rmi.ServerError;
import java.util.List;

@RestController
@RequestMapping("/api/v1/mail")
// @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MECHANIC')")
public class MailQueueController {

    MailQueueService mailQueueService;
    InvoiceService invoiceService;

    @Autowired
    public MailQueueController(MailQueueService mailQueueService, InvoiceService invoiceService) {
        this.mailQueueService = mailQueueService;
        this.invoiceService = invoiceService;
    }

    /**
     * Sends an invoice email to the mail queue for processing.
     *
     * @param invoiceId the ID of the invoice to be sent to the mail queue
     * @return a {@link ResponseEntity} indicating the result of the operation:
     * <ul>
     *     <li>{@code 200 OK} if the invoice was successfully queued for email</li>
     *     <li>{@code 400 BAD_REQUEST} if the invoice file could not be found</li>
     *     <li>{@code 502 BAD_GATEWAY} if there was an error connecting to the mail server</li>
     *     <li>{@code 404 NOT_FOUND} if the invoice was not found</li>
     *     <li>{@code 500 INTERNAL_SERVER_ERROR} if an unexpected error occurred</li>
     * </ul>
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(path = "/{invoiceId}")
    public ResponseEntity<?> sendMailToQueue(@PathVariable Integer invoiceId) {
        try {
            Invoice invoice = invoiceService.findById(invoiceId);
            mailQueueService.sendInvoiceToMailQueue(invoice);
            invoice.setSent(true);
            invoiceService.update(invoice);
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (FileNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorInfo("Soubor s fakturou nenalezen: " + e.getMessage(),"/api/v1/mail/{invoiceId}"));
        } catch (MailServerConectionException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .body(new ErrorInfo("Chyba při odesílání na mail server: " + e.getMessage(),"/api/v1/mail/{invoiceId}"));
        } catch (NullPointerException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorInfo("Faktura nebyla nalezena.","/api/v1/mail/{invoiceId}"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorInfo("Neočekávaná chyba: " + e.getMessage(),"/api/v1/mail/{invoiceId}"));
        }
    }


}
