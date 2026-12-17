package ru.edu.pr12;

/** Фабрика: только создаёт канал по типу, не проверяет адресата и не отправляет (R5). */
public class ChannelFactory {

    public NotificationChannel get(ChannelType t) {                        // TODO 5
        return switch (t) {                    // единственное место со switch по ChannelType
            case EMAIL -> new EmailChannel();
            case SMS -> new SmsChannel();
            case INTERNAL -> new InternalChannel();
        };
    }
}
