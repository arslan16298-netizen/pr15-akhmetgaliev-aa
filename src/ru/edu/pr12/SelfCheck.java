package ru.edu.pr12;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Точка входа и раннер проверок (без JUnit).
 *   java ru.edu.pr12.SelfCheck               - 18 базовых проверок + проверки варианта 2
 *   java ru.edu.pr12.SelfCheck --csv [файл]  - data-driven режим (по умолчанию data/sample.csv)
 *   java ru.edu.pr12.SelfCheck --interactive - путь к файлу вводится через System.in
 */
public class SelfCheck {

    private static int pass = 0;
    private static int fail = 0;

    // ---------- Вариант 2, часть Б ----------
    /** Укладывается ли SMS-сообщение длиной len в лимит 160 (остальные правила выполнены). */
    public static boolean addSmsLengthTest(int len) {
        NotificationRequest r = new NotificationRequest(ChannelType.SMS, "+79990000000", "x".repeat(len));
        return new SmsChannel().supports(r);
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].equals("--csv")) {
            Path file = Path.of(args.length > 1 ? args[1] : "data/sample.csv");
            System.exit(processFile(file) ? 0 : 1);
        }
        if (args.length > 0 && args[0].equals("--interactive")) {
            System.exit(interactive() ? 0 : 1);
        }
        runUnitChecks();
        System.out.println("-----");
        System.out.println("Итого: PASS " + pass + ", FAIL " + fail);
        System.exit(fail == 0 ? 0 : 1);
    }

    // ---------- Unit-проверки ----------
    private static void runUnitChecks() {
        NotificationRequest req = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hello");
        check(1, "NotificationRequest: accessor-методы", req.type() == ChannelType.EMAIL
                && req.recipient().equals("user@example.com") && req.message().equals("hello"));

        EmailChannel email = new EmailChannel();
        check(2, "EmailChannel.supports(user@example.com) = true", email.supports(email("user@example.com")));
        check(3, "EmailChannel.supports(user) = false", !email.supports(email("user")));
        NotificationResult er = email.send(email("user@example.com"));
        check(4, "EmailChannel.send -> success=true", er.success() && er.details().contains("user@example.com"));

        SmsChannel sms = new SmsChannel();
        check(5, "SmsChannel.supports(+79990000000) = true", sms.supports(sms("+79990000000", "Code 1234")));
        check(6, "SmsChannel.supports(89990000000) = false (нет +)", !sms.supports(sms("89990000000", "Code")));
        NotificationResult sr = sms.send(sms("+79990000000", "Code 1234"));
        check(7, "SmsChannel.send -> success=true", sr.success() && sr.details().contains("+79990000000"));

        InternalChannel in = new InternalChannel();
        check(8, "InternalChannel.supports(u-100) = true", in.supports(internal("u-100")));
        check(9, "InternalChannel.supports(\"\") = false", !in.supports(internal("")));

        ChannelFactory f = new ChannelFactory();
        check(10, "ChannelFactory.get(EMAIL) -> EmailChannel", f.get(ChannelType.EMAIL).getClass() == EmailChannel.class);
        check(11, "ChannelFactory.get(SMS) -> SmsChannel", f.get(ChannelType.SMS).getClass() == SmsChannel.class);
        check(12, "ChannelFactory.get(INTERNAL) -> InternalChannel",
                f.get(ChannelType.INTERNAL).getClass() == InternalChannel.class);

        NotificationService svc = new NotificationService(new ChannelFactory());
        check(13, "notify(EMAIL, корректный адрес) -> success=true", svc.notify(email("user@example.com")).success());
        NotificationResult bad = svc.notify(sms("89990000000", "Code"));
        check(14, "notify(SMS, плохой телефон) -> false, \"invalid recipient\"",
                !bad.success() && bad.details().equals("invalid recipient"));
        check(15, "notify(INTERNAL, пустой recipient) -> success=false", !svc.notify(internal("")).success());
        NotificationResult nullType = svc.notify(new NotificationRequest(null, "a@b.c", "hi"));
        check(16, "notify(type=null) -> контролируемая ошибка, без исключения", !nullType.success());
        NotificationResult noMsg = svc.notify(new NotificationRequest(ChannelType.EMAIL, "a@b.c", ""));
        check(17, "notify(пустой message) -> контролируемая ошибка (R2)", !noMsg.success());
        check(18, "DI: сервис использует канал из фейковой фабрики", checkFakeFactory());

        // ---- Вариант 2, часть А: SMS не длиннее 160 символов ----
        check(19, "А1: SMS, сообщение 160 символов -> supports = true (граница включена)",
                sms160(160).supports(sms("+79990000000", "x".repeat(160))));
        check(20, "А2: SMS, сообщение 161 символ -> supports = false",
                !sms160(161).supports(sms("+79990000000", "x".repeat(161))));
        check(21, "А3: notify(SMS, 160 символов) -> success=true",
                svc.notify(sms("+79990000000", "x".repeat(160))).success());
        check(22, "А4: notify(SMS, 161 символ) -> success=false (дефект «без проверки» исправлен)",
                !svc.notify(sms("+79990000000", "x".repeat(161))).success());
        // ---- Вариант 2, часть Б: addSmsLengthTest ----
        check(23, "Б1: addSmsLengthTest(160) == true", addSmsLengthTest(160));
        check(24, "Б2: addSmsLengthTest(161) == false", !addSmsLengthTest(161));
        check(25, "Б3: addSmsLengthTest(1) == true", addSmsLengthTest(1));
        check(26, "Б4: addSmsLengthTest(1000) == false", !addSmsLengthTest(1000));
        // ---- граница телефона (11 символов с плюсом) ----
        check(27, "SMS: номер из 11 символов (+7999000000) проходит, из 10 (+799900000) - нет",
                sms.supports(sms("+7999000000", "t")) && !sms.supports(sms("+799900000", "t")));
        check(28, "SMS: буква в номере (+7999000000a) -> false", !sms.supports(sms("+7999000000a", "t")));
    }

    private static SmsChannel sms160(int ignored) { return new SmsChannel(); }

    /** Фейковая фабрика на Map: сервис получает заранее подготовленный канал и ничего не знает о подмене. */
    private static boolean checkFakeFactory() {
        int[] sendCalls = {0};
        NotificationChannel prepared = new NotificationChannel() {
            @Override public boolean supports(NotificationRequest r) { return true; }
            @Override public NotificationResult send(NotificationRequest r) {
                sendCalls[0]++;
                return new NotificationResult(true, "fake channel used");
            }
        };
        Map<ChannelType, NotificationChannel> map = new EnumMap<>(ChannelType.class);
        map.put(ChannelType.EMAIL, prepared);
        ChannelFactory fake = new ChannelFactory() {
            @Override public NotificationChannel get(ChannelType t) { return map.get(t); }
        };
        NotificationResult res = new NotificationService(fake).notify(email("whatever@x"));
        return res.success() && res.details().equals("fake channel used") && sendCalls[0] == 1;
    }

    // ---------- data-driven режим ----------
    private static final Pattern EXPECT = Pattern.compile("#\\s*(OK|FAIL)\\b");

    static boolean processFile(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            System.out.println("Файл не найден: " + file);
            return false;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        NotificationService svc = new NotificationService(new ChannelFactory());
        int ok = 0, bad = 0, format = 0, sent = 0, rejected = 0;
        for (int i = 0; i < lines.size(); i++) {
            String raw = lines.get(i);
            if (raw.stripLeading().startsWith("#")) continue;                // комментарий
            String expect = null;
            Matcher m = EXPECT.matcher(raw);
            int hash = raw.indexOf('#');
            if (hash >= 0) {
                if (m.find()) expect = m.group(1);
                raw = raw.substring(0, hash).stripTrailing();                // инлайн-комментарий
            }
            if (raw.isEmpty()) continue;
            if (i == 0 && raw.startsWith("type;")) continue;                // заголовок
            String[] f = raw.split(";", -1);
            String where = "строка " + (i + 1) + ": "
                    + (raw.length() > 60 ? raw.substring(0, 40) + "...[" + f[f.length - 1].length() + " симв.]" : raw);
            if (f.length != 3) {
                System.out.println("ERR  " + where + " -> нужно 3 поля, найдено " + f.length);
                format++;
                continue;
            }
            if (!f[0].equals(f[0].trim()) || !f[1].equals(f[1].trim()) || !f[2].equals(f[2].trim())) {
                System.out.println("ERR  " + where + " -> пробелы вокруг полей не допускаются");
                format++;
                continue;
            }
            ChannelType type;
            try {
                type = ChannelType.valueOf(f[0]);
            } catch (IllegalArgumentException ex) {
                System.out.println("ERR  " + where + " -> неизвестный тип канала: " + f[0]);
                format++;
                continue;
            }
            NotificationResult res = svc.notify(new NotificationRequest(type, f[1], f[2]));
            if (res.success()) sent++; else rejected++;
            String shown = (res.success() ? "success=true  " : "success=false ") + res.details();
            if (expect == null) {
                System.out.println("INFO " + where + " -> " + shown);
                continue;
            }
            boolean same = expect.equals("OK") == res.success();
            System.out.println((same ? "PASS " : "FAIL ") + where + " -> " + shown);
            if (same) ok++; else bad++;
        }
        System.out.println("-----");
        System.out.println("Отправлено: " + sent + ", отклонено: " + rejected);
        System.out.println("Итого: PASS " + ok + ", FAIL " + bad + ", ошибок формата " + format);
        return bad == 0 && format == 0;
    }

    // ---------- интерактивный режим ----------
    static boolean interactive() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        System.out.print("Введите путь к CSV-файлу (Enter = data/sample.csv): ");
        System.out.flush();
        String s = in.readLine();
        String path = (s == null || s.isBlank()) ? "data/sample.csv" : s.trim();
        return processFile(Path.of(path));
    }

    // ---------- вспомогательные ----------
    private static NotificationRequest email(String to) { return new NotificationRequest(ChannelType.EMAIL, to, "hello"); }
    private static NotificationRequest sms(String to, String text) { return new NotificationRequest(ChannelType.SMS, to, text); }
    private static NotificationRequest internal(String to) { return new NotificationRequest(ChannelType.INTERNAL, to, "hello"); }

    private static void check(int n, String name, boolean ok) {
        if (ok) pass++; else fail++;
        System.out.printf("%s #%02d %s%n", ok ? "PASS" : "FAIL", n, name);
    }
}
