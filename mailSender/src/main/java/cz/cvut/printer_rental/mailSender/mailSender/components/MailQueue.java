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


/**
 * The {@code MailQueue} class handles a queue of mail-related data transfer objects ({@code MailInfoDTO}).
 * This class provides thread-safe methods to add, remove, and check mail items within the queue,
 * ensuring that duplicate entries are not allowed. Notifications are sent to registered listeners when
 * new items are added to the queue.
 *
 * This class is designed for managing email operations in a concurrent environment and relies on
 * the {@link ListenerNotificationService} to notify listeners of state changes.
 */
@Component
public class MailQueue {
    private static final Logger logger = LoggerFactory.getLogger(MailQueue.class);
    private final Queue<MailInfoDTO> queue = new ConcurrentLinkedQueue<>();
    private final ListenerNotificationService listenerNotificationService;

    public MailQueue(ListenerNotificationService listenerNotificationService) {
        this.listenerNotificationService = listenerNotificationService;
    }

    /**
     * Adds a list of {@link MailInfoDTO} objects to the mail queue. If any object in the list is already present
     * in the queue, it logs an error message and continues processing the remaining items. After processing,
     * it logs the total number of mails added and the current size of the queue. If the queue is not empty after
     * this operation, it triggers a notification to listeners.
     *
     * @param mailInfoDTOS the list of {@link MailInfoDTO} objects to be added to the queue
     */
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
/**
 * Adds a MailInfoDTO object to the queue if it is not already present.
 * If the object already exists in the queue, an exception is thrown.
 *
 * @param mailInfoDTO the MailInfoDTO object to be added to the queue
 * @throws AlreadyInQueueException if the specified MailInfoDTO is already present in the queue
 */ /*
* check for duplicity and add to queue*/
    public synchronized void addToQueue(MailInfoDTO mailInfoDTO) throws AlreadyInQueueException  {
        if (!queue.contains(mailInfoDTO)) {
            queue.add(mailInfoDTO);
        } else {
            throw new AlreadyInQueueException("Mail with invoice ID: " + mailInfoDTO.getInvoiceId() +
                    " for customer email: " + mailInfoDTO.getCustomerMail() + " is already present in queue");
        }
    }

    /**
     * Removes and returns the head of the mail queue if it is not empty. If the queue is empty,
     * a log entry will be generated indicating that the queue is empty.
     *
     * @return the head of the queue if present, or {@code null} if the queue is empty
     */ /*
    * Return adn remove head of queue if not empty or null*/
    public synchronized MailInfoDTO pop() {
        MailInfoDTO mail = queue.poll();
        if (mail == null) {
            logger.info("Mail queue is empty");
        }
        return mail;
    }

    /**
     * Checks whether the queue is empty.
     *
     * @return {@code true} if the queue contains no elements, {@code false} otherwise.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
