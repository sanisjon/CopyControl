package cz.cvut.printer_rental.mailSender.mailSender.rest;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.service.QueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailSender;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mail/queue")
public class QueueController {
    private final QueueService queueService;

    @Autowired
    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> receiveMailInfoList(@RequestBody List<MailInfoDTO> mailInfoList) {

        System.out.println("Received mail info list");
        mailInfoList.forEach(mailInfoDTO -> {
            System.out.println(mailInfoDTO.getInvoiceId());
        });

        queueService.loadQueue(mailInfoList);
        return ResponseEntity.status(HttpStatus.OK).body("Mail information received successfully");
    }
}
