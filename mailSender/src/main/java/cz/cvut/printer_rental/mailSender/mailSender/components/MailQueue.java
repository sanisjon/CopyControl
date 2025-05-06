package cz.cvut.printer_rental.mailSender.mailSender.components;

import cz.cvut.printer_rental.dto.request.MailInfoDTO;
import cz.cvut.printer_rental.mailSender.mailSender.Exception.AlreadyInQueueException;
import cz.cvut.printer_rental.mailSender.mailSender.listener.ListenerNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/****
 *ConcurrentLinkedQueue místo ArrayList – zabráníme tak možným problémům při souběžném přístupu k frontě
 */
@Component
public class MailQueue {
    private static final Logger logger = LoggerFactory.getLogger(MailQueue.class);
    private final Queue<MailInfoDTO> queue = new ConcurrentLinkedQueue<>();
    private final ListenerNotificationService listenerNotificationService;

    public MailQueue(ListenerNotificationService listenerNotificationService) {
        this.listenerNotificationService = listenerNotificationService;
    }

    public synchronized void addToQueue(List<MailInfoDTO> mailInfoDTOS) {
        for (MailInfoDTO mailInfoDTO : mailInfoDTOS) {
            try {
                addToQueue(mailInfoDTO);
            } catch (AlreadyInQueueException e) {
                logger.error(e.getMessage());
            }
        }
        logger.info("{} mails added to queue", mailInfoDTOS.size());
        logger.info("{} mails in queue", queue.size());
        System.out.println("Queue size: " + queue.size());
        if (!isEmpty()) {
            listenerNotificationService.notifyListeners();
        }
    }
/*
* check for duplicity and add to queue*/
    public synchronized void addToQueue(MailInfoDTO mailInfoDTO) throws AlreadyInQueueException  {
        if (!queue.contains(mailInfoDTO)) {
            queue.add(mailInfoDTO);
        } else {
            throw new AlreadyInQueueException("Mail with invoice ID: " + mailInfoDTO.getInvoiceId() +
                    " for customer email: " + mailInfoDTO.getCustomerMail() + " is already present in queue");
        }
    }

    /*
    * Return adn remove head of queue if not empty or null*/
    public synchronized MailInfoDTO pop() {
        MailInfoDTO mail = queue.poll();
        if (mail == null) {
            logger.info("Mail queue is empty");
        }
        return mail;
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
