package cz.cvut.printer_rental.mailSender.mailSender;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.service.EmailSenderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TestSend implements CommandLineRunner {
    private final EmailSenderService emailSenderService;

    @Autowired
    public TestSend(EmailSenderService emailSenderService) {
        this.emailSenderService = emailSenderService;
    }

    @Override
    public void run(String... args) throws Exception {

    }
}
