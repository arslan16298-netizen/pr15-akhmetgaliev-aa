# ПР15. Базовые паттерны проектирования на прикладной задаче

Студент: Ахметгалиев Арслан Альбертович, группа ЭФБО-17-25. Вариант 2.

Модуль уведомлений: Strategy (`NotificationChannel` + три канала), Factory (`ChannelFactory`),
Dependency Injection через конструктор (`NotificationService`), принцип OCP.
Вариант 2: SMS-сообщение не длиннее 160 символов (`SmsChannel.supports`), метод
`SelfCheck.addSmsLengthTest(int len)`.

## Сборка и запуск (JDK 17+, без внешних библиотек)

```bash
./run_selfcheck.sh                  # Linux / macOS: 28 проверок
run_selfcheck.bat                   # Windows
./run_selfcheck.sh --csv            # data-driven режим, файл data/sample.csv
./run_selfcheck.sh --interactive    # путь к CSV вводится через System.in
```

Или вручную:

```bash
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out ru.edu.pr12.SelfCheck
```

## Структура

```
src/ru/edu/pr12/   NotificationChannel, NotificationRequest, NotificationResult, ChannelType,
                   EmailChannel, SmsChannel, InternalChannel, ChannelFactory,
                   NotificationService, SelfCheck
data/sample.csv    type;recipient;message  (# – комментарии, #OK / #FAIL – ожидаемый результат)
diagrams/          activity.dot/.png, class.dot/.png
DECISIONS.md       описание варианта и ответы на вопросы
REPORT.docx        отчёт
```

Репозиторий: https://github.com/arslan16298-netizen/pr15-akhmetgaliev-aa
