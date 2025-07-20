package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
import cz.cvut.printer_rental.exception.CustomerNotFoundException;
import cz.cvut.printer_rental.exception.NotAvailableException;
import cz.cvut.printer_rental.exception.PrinterNotFoundException;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Printer;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class PrinterDataService {
    private final PrinterService printerService;
    private final CustomerService customerService;

    @Autowired
    public PrinterDataService(PrinterService printerService, CustomerService customerService) {
        this.printerService = printerService;
        this.customerService = customerService;
    }
    /**
     * Updates details of a printer service associated with a specific customer.
     * This method identifies the customer using either the company name or email provided.
     * Once the customer is identified, it searches for the printer with the specific IP address.
     * The toner levels, black & white copies count, colored copies count,
     * as well as the last updated timestamp of the printer are updated.
     *
     * @param printerData The data request object containing printer details such as
     *                    customer's name, printer IP address, toner levels, and copy counts
     *                    to be updated.
     * @throws NotAvailableException If the printer service is not available or encounters an issue.
     */
    public void updatePrinterService(PrinterDataRequest printerData) throws NotAvailableException {
        Objects.requireNonNull(printerData);

        Customer customer = customerService.getCustomerByCompanyName(printerData.getCustomerName());
        if (customer == null) {
            customer = customerService.getCustomerByEmail(printerData.getCustomerName());
            if (customer == null) {
                throw new CustomerNotFoundException(printerData.getCustomerName());
            }
        }

        List<Printer> printers = printerService.findByCustomer(customer.getId());
        if (printers.isEmpty()) {
            throw new PrinterNotFoundException("No printers found for customer: " + customer.getCompanyName());
        }

        Printer targetPrinter = printers.stream()
                .filter(printer -> Objects.equals(printer.getIpAddress(), printerData.getPrinterIp()))
                .findFirst()
                .orElseThrow(() -> new PrinterNotFoundException("Printer with IP not found for customer: " + printerData.getPrinterIp()));

        targetPrinter.setBlackTonerLevel(printerData.getBlackTonerLevel());
        targetPrinter.setCyanTonerLevel(printerData.getCyanTonerLevel());
        targetPrinter.setMagentaTonerLevel(printerData.getMagentaTonerLevel());
        targetPrinter.setYellowTonerLevel(printerData.getYellowTonerLevel());

        targetPrinter.setCURRENTNumOfBWCopy(printerData.getBlackCount());
        targetPrinter.setCURRENTNumOfColorCopy(printerData.getWhiteCount());
        targetPrinter.setLastUpdated(LocalDateTime.now());

        printerService.update(targetPrinter);
    }



}
