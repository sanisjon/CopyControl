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

    /*
    * Load received MailInfoDTO in to queue and check for duplicity
    * */
    public void loadQueue(List<MailInfoDTO> mailInfoList) {
        logger.info("Loading queue. {} elements", mailInfoList.size());
        mailQueue.addToQueue(mailInfoList);
    }
    /* Return head of queue if not empty or null*/
    public MailInfoDTO pop(){
        return mailQueue.pop();
    }
}
