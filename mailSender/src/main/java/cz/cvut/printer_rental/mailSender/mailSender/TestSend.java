//package cz.cvut.printer_rental.mailSender.mailSender;
//
//import cz.cvut.printer_rental.dto.request.MailInfoDTO;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class TestSend implements CommandLineRunner {
//    private final EmailSenderService emailSenderService;
//
//    @Autowired
//    public TestSend(EmailSenderService emailSenderService) {
//        this.emailSenderService = emailSenderService;
//    }
//
//    @Override
//    public void run(String... args) throws Exception {
//        MailInfoDTO mailInfoDTO = new MailInfoDTO("jonassanislo@gmail.com", "15-16", 2);
//        emailSenderService.sendEmail(mailInfoDTO);
//    }
//}
