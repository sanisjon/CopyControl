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

    /**
     * Adds the given list of {@link MailInfoDTO} objects to the queue for processing.
     * Logs the number of elements being processed and delegates the task of adding
     * them to the underlying queue management system. This method ensures that each
     * item in the list is handled, while potentially checking for duplicates based
     * on the behavior of the underlying queue implementation.
     *
     * @param mailInfoList a list of {@link MailInfoDTO} objects containing email-related
     *                     information to be added to the queue for processing.
     */ /*
    * Load received MailInfoDTO in to queue and check for duplicity
    * */
    public void loadQueue(List<MailInfoDTO> mailInfoList) {
        logger.info("Loading queue. {} elements", mailInfoList.size());
        mailQueue.addToQueue(mailInfoList);
    }
    /**
     * Removes and retrieves the head of the mail queue. If the queue is empty,
     * logs a message and returns {@code null}.
     *
     * @return the head of the queue as a {@link MailInfoDTO} if present,
     *         or {@code null} if the queue is empty
     */
    /* Return head of queue if not empty or null*/
    public MailInfoDTO pop(){
        return mailQueue.pop();
    }
}
