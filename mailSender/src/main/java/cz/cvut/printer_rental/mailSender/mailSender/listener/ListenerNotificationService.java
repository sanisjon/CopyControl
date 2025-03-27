package cz.cvut.printer_rental.mailSender.mailSender.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ListenerNotificationService {
    private final List<EventListener> subscribers = new ArrayList<>();


    @Autowired
    public ListenerNotificationService(MailQueueListener mailQueueListener) {
        subscribers.add(mailQueueListener);
    }

    public void subscribe(EventListener subscriber) {

        if (!subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }
    public void unsubscribe(EventListener subscriber) {
        if (subscribers.contains(subscriber)) {
            subscribers.remove(subscriber);
        }
    }
    public void notifyListeners(){
        subscribers.forEach(EventListener::update);
    }
}
