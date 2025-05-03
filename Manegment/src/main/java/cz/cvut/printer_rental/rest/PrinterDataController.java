package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
import cz.cvut.printer_rental.exception.CustomerNotFoundException;
import cz.cvut.printer_rental.exception.NotAvailableException;
import cz.cvut.printer_rental.exception.PrinterNotFoundException;
import cz.cvut.printer_rental.model.Customer;
import cz.cvut.printer_rental.model.Printer;
import cz.cvut.printer_rental.service.CustomerService;
import cz.cvut.printer_rental.service.PrinterDataService;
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

    private final PrinterDataService printerDataService;

    @Autowired
    public PrinterDataController(PrinterDataService printerDataService) {
        this.printerDataService = printerDataService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> receivePrinterData(@RequestBody PrinterDataRequest printerData) {
        System.out.println(printerData.toString());
        Map<String, Object> response = new HashMap<>();
        try {
            printerDataService.updatePrinterService(printerData);
            response.put("success", true);
            return ResponseEntity.status(200).body(response);
        } catch (CustomerNotFoundException | PrinterNotFoundException e1) {
            logger.warn(e1.getMessage());
            response.put("success", false);
            response.put("error", e1.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (NotAvailableException e2) {
            logger.warn(e2.getMessage());
            response.put("success", false);
            response.put("error", "Resource not available.");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        } catch (Exception e3) {
            logger.warn(e3.getMessage());
            response.put("success", false);
            response.put("error", "Unexpected error.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


}
