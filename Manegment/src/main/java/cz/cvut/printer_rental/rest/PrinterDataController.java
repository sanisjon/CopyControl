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

    /**
     * Constructs a new PrinterDataController and injects the PrinterDataService.
     *
     * @param printerDataService The service instance responsible for handling printer-related operations.
     */
    @Autowired
    public PrinterDataController(PrinterDataService printerDataService) {
        this.printerDataService = printerDataService;
    }

    /**
     * Handles the reception of printer data and updates the printer service with the provided details.
     * If the operation is successful, it returns a response indicating success.
     * In case of an error, appropriate error details are included in the response.
     *
     * @param printerData The request body containing printer data details, including customer name,
     *                    printer IP address, toner levels, and usage statistics.
     * @return A {@link ResponseEntity} containing a map with information on the result of the operation:
     *         - "success": A boolean indicating if the operation was successful.
     *         - "error": A string describing the error, when applicable.
     *         The status code reflects the result:
     *         - 200 OK for a successful update.
     *         - 400 BAD REQUEST if customer or printer is not found.
     *         - 503 SERVICE UNAVAILABLE if the resource is not available.
     *         - 500 INTERNAL SERVER ERROR for unexpected errors.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> receivePrinterData(@RequestBody PrinterDataRequest printerData) {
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
