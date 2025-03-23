package cz.cvut.printer_rental.mailSender.mailSender;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/queue")
public class QueueController {
    @PostMapping("/send")
    public ResponseEntity<String> receiveMailInfoList(@RequestBody List<MailInfoDTO> mailInfoList) {
        // Process the received list

        for (MailInfoDTO mailInfo : mailInfoList) {
            System.out.println("Processing mail info: " + mailInfo);
        }
        return ResponseEntity.status(HttpStatus.OK).body("Mail information received successfully");
    }
    @GetMapping("/get")
    public ResponseEntity<String> getTest(){
        return ResponseEntity.status(HttpStatus.OK).body("Test");
    }
}
