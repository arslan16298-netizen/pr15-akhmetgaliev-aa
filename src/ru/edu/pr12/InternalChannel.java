package ru.edu.pr12;

/** Внутренний канал: идентификатор не null и не blank. */
public class InternalChannel implements NotificationChannel {

    @Override
    public boolean supports(NotificationRequest r) {
        return r.recipient() != null && !r.recipient().isBlank();
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "internal message delivered to " + r.recipient());
    }
}
