package ru.edu.pr12;

/** Иммутабельный результат отправки: признак успеха и описание. */
public record NotificationResult(boolean success, String details) {}
