package ru.edu.pr12;

/**
 * Канал SMS: номер начинается с «+», длина не меньше 11, после плюса только цифры.
 * Вариант 2, часть А: сообщение не длиннее 160 символов.
 */
public class SmsChannel implements NotificationChannel {

    static final int MIN_PHONE_LENGTH = 11;
    static final int MAX_MESSAGE_LENGTH = 160;     // вариант 2

    @Override
    public boolean supports(NotificationRequest r) {                       // TODO 3 + вариант 2
        String to = r.recipient();
        if (to == null || !to.startsWith("+") || to.length() < MIN_PHONE_LENGTH) return false;
        for (int i = 1; i < to.length(); i++) {
            if (!Character.isDigit(to.charAt(i))) return false;
        }
        String text = r.message();
        return text == null || text.length() <= MAX_MESSAGE_LENGTH;
    }

    @Override
    public NotificationResult send(NotificationRequest r) {                // TODO 4
        return new NotificationResult(true, "sms sent to " + r.recipient());
    }
}
