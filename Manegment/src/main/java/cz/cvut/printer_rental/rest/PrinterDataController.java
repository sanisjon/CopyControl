package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.service.CustomerService;
import cz.cvut.printer_rental.service.PrinterService;
import cz.cvut.printer_rental.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/printers/data")
public class PrinterDataController {

    private static final Logger logger = LoggerFactory.getLogger(PrinterDataController.class);

    private final PrinterService printerService;
    private final UserService userService;
    private final CustomerService customerService;


    @Autowired
    public PrinterDataController(PrinterService printerService, UserService userService, CustomerService customerService) {
        this.printerService = printerService;
        this.userService = userService;
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> receivePrinterData(@RequestBody PrinterDataRequest printerData) {
        System.out.println(printerData.toString());
        Map<String, Object> response = new HashMap<>();
        try {
//            CUSTOMER
            Customer customer = customerService.getCustomerByCompanyName(printerData.getCustomerName());
            Objects.requireNonNull(customer);
//            PRINTERS
            List<Printer> printers = printerService.findByCustomer(customer.getId());
            if (printers.isEmpty()) {
                response.put("success", false);
                return ResponseEntity.ok(response);
            }
//            TARGET PRINTER
            Printer targetPrinter = printers.stream().filter(printer -> Objects.equals(printer.getIpAddress(), printerData.getPrinterIp())).findFirst().orElse(null);
            if (targetPrinter == null) {
                response.put("success", false);
                return ResponseEntity.ok(response);
            }
//            TODO

        }catch (Exception e) {
            e.printStackTrace();
        }
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
}
