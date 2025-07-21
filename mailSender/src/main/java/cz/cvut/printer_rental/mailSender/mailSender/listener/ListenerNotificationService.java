package cz.cvut.printer_rental.mailSender.mailSender.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ListenerNotificationService {
    private final List<EventListener> subscribers = new ArrayList<>();


    /**
     * Constructs a {@code ListenerNotificationService} instance and subscribes the given
     * {@code MailQueueListener} to the notification service.
     *
     * @param mailQueueListener the {@code MailQueueListener} instance to be subscribed for handling events.
     */
    @Autowired
    public ListenerNotificationService(MailQueueListener mailQueueListener) {
        subscribers.add(mailQueueListener);
    }

    /**
     * Subscribes a new {@link EventListener} to the notification service.
     * <p>
     * If the specified subscriber is already subscribed, no action is taken.
     * </p>
     *
     * @param subscriber the {@link EventListener} instance to subscribe to the notification service.
     *                   Cannot be null.
     */
    public void subscribe(EventListener subscriber) {

        if (!subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }
    /**
     * Unsubscribes a specific {@link EventListener} from the notification service.
     * If the provided subscriber exists in the list of current subscribers,
     * it will be removed, stopping it from receiving further updates.
     *
     * @param subscriber the {@link EventListener} to be removed from the subscription list
     */
    public void unsubscribe(EventListener subscriber) {
        if (subscribers.contains(subscriber)) {
            subscribers.remove(subscriber);
        }
    }
    /**
     * Notifies all subscribed {@link EventListener} instances by invoking their {@code update} method.
     * <p>
     * This method iterates through the list of registered listeners and triggers the {@link EventListener#update()}
     * method on each one. Subscribed listeners are expected to react to this notification, performing their
     * respective event-handling logic.
     * </p>
     * <p>
     * The {@code notifyListeners} method is typically called when an event occurs that requires the attention
     * of all subscribers. It operates in the context of a publish/subscribe pattern where listeners
     * handle specific tasks upon being notified.
     * </p>
     */
    public void notifyListeners(){
        subscribers.forEach(EventListener::update);
    }
}
