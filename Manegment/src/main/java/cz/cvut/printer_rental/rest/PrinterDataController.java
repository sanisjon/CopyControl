package cz.cvut.printer_rental.rest;

import cz.cvut.printer_rental.dto.request.PrinterDataRequest;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/printers/data")
public class PrinterDataController {

    private static final Logger logger = LoggerFactory.getLogger(PrinterDataController.class);

    private final PrinterService printerService;
    private final UserService userService;


    @Autowired
    public PrinterDataController(PrinterService printerService, UserService userService) {
        this.printerService = printerService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> receivePrinterData(@RequestBody PrinterDataRequest printerData) {
        System.out.println(printerData.toString());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
}
