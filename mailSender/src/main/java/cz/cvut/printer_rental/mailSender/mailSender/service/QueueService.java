package cz.cvut.printer_rental.mailSender.mailSender.service;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.components.MailQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueueService {

    private final static Logger logger = LoggerFactory.getLogger(QueueService.class);
    private final MailQueue mailQueue;

    @Autowired
    public QueueService(MailQueue mailQueue) {
        this.mailQueue = mailQueue;
    }

    public void loadQueue(List<MailInfoDTO> mailInfoList) {
        System.out.println("Loading queue...");
        mailQueue.addToQueue(mailInfoList);
    }
    public MailInfoDTO pop(){
        if(mailQueue.isEmpty()) return null;
        return mailQueue.pop();
    }
    public boolean isEmpty() {
        return mailQueue.isEmpty();
    }
}
