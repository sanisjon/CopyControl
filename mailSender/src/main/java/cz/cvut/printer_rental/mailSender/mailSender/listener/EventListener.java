package cz.cvut.printer_rental.mailSender.mailSender.listener;

/**
 * Represents a listener for handling specific events within the system.
 * <p>
 * Classes implementing this interface are expected to provide functionality
 * to react to event occurrences by overriding the {@code update} method.
 * </p>
 * <p>
 * The {@code EventListener} is often used in scenarios where multiple
 * components are notified of changes or events in a publish/subscribe
 * pattern. Implementations subscribe to a notification service and can be
 * triggered to perform specific actions when the service invokes them.
 * </p>
 */
public interface EventListener {
    void update();
}
