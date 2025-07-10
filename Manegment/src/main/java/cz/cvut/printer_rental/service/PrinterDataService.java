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
    public void updatePrinterService(PrinterDataRequest printerData) throws NotAvailableException {
        Objects.requireNonNull(printerData);

//        Identifikace dle email, pro případ že se jedná o fyzicou osobu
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
