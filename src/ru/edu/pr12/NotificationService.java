package ru.edu.pr12;

/** Сервис: координирует выбор канала и отправку, работает только через интерфейс (R3). */
public class NotificationService {

    private final ChannelFactory factory;                       // DI через конструктор

    public NotificationService(ChannelFactory f) { factory = f; }

    public NotificationResult notify(NotificationRequest r) {
        // TODO A1 на диаграмме: проверка общих данных запроса до выбора канала
        if (r == null || r.type() == null)
            return new NotificationResult(false, "invalid request: type is null");
        if (r.recipient() == null || r.recipient().isBlank())
            return new NotificationResult(false, "invalid recipient");
        if (r.message() == null || r.message().isBlank())
            return new NotificationResult(false, "invalid request: message is empty");

        NotificationChannel c = factory.get(r.type());
        if (!c.supports(r)) return new NotificationResult(false, "invalid recipient");
        return c.send(r);
    }
}
