package cz.cvut.printer_rental.service;

import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
import cz.cvut.printer_rental.exception.NotAvailableException;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Printer;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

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

    public void updatePrinterService(PrinterDataRequest printerData) {
        Objects.requireNonNull(printerData);
        Customer customer = customerService.getCustomerByCompanyName(printerData.getCustomerName());
        Objects.requireNonNull(customer);
        List<Printer> printers = printerService.findByCustomer(customer.getId());
        if (printers.isEmpty()) {throw new IllegalStateException("No printers found for customer: " + customer.getCompanyName());}
//        TARGET PRINTER
        Printer targetPrinter = printers.stream().filter(printer -> Objects.equals(printer.getIpAddress(), printerData.getPrinterIp())).findFirst().orElseThrow(new NullPointerException);
        targetPrinter.setBlackTonerLevel(printerData.getBlackTonerLevel());
        targetPrinter.setCyanTonerLevel(printerData.getCyanTonerLevel());
        targetPrinter.setMagentaTonerLevel(printerData.getMagentaTonerLevel());
        targetPrinter.setYellowTonerLevel(printerData.getYellowTonerLevel());

        targetPrinter.setCURRENTNumOfBWCopy(printerData.getBlackCount());

//TODO

    }
}
