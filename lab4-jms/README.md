# Практическая работа №4 — JMS (автосервис)

Развитие приложения из ПР1: любое изменение справочника **автомобилей** и **заказов-нарядов**
порождает JMS-сообщение. Два MDB его обрабатывают:

| Компонент | Назначение |
|---|---|
| `service/ChangePublisher` | публикует событие изменения в очередь `jms/AutoChangeLogQueue` и в тему `jms/AutoNotificationTopic` |
| `jms/ChangeLogMdb` | читает очередь, проверяет тип и структуру сообщения, пишет строку в таблицу `change_log` |
| `jms/NotificationMdb` | читает тему, проверяет событие по правилам и отправляет e-mail |

Используется **GlassFish 7.1.1** (встроенный OpenMQ) и **JavaMail** через локальный SMTP-сервер **Mailpit**.
Деплой, как и в ПР1, выполняется из командной строки (`asadmin`), без IDE.

## Стек и версии

- JDK 21 (Temurin 21.0.13.1), GlassFish 7.1.1, Maven 3.9.9.
- PostgreSQL 17, порт 5433, БД `autoservice`, пользователь `postgres` / `postgres`.
- Mailpit 1.34.1: SMTP `localhost:1025`, веб-интерфейс <http://localhost:8025>.

## 1. СУБД и таблица журнала

```powershell
$rt = "$env:LOCALAPPDATA\aks2026"
& "$rt\pgsql\bin\pg_ctl.exe" -D "$rt\pgdata" -o "-p 5433" -l "$rt\pg.log" -w start
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/01_schema.sql
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/02_data.sql
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/03_changelog.sql
```

Таблица журнала:

```sql
CREATE TABLE change_log (
    id          BIGSERIAL PRIMARY KEY,
    operation   VARCHAR(20)  NOT NULL,   -- CREATE / UPDATE / DELETE
    entity_name VARCHAR(60)  NOT NULL,   -- Car / RepairOrder
    entity_id   BIGINT,                  -- идентификатор изменённой записи
    summary     VARCHAR(500) NOT NULL,   -- суть изменения
    changed_at  TIMESTAMP    NOT NULL
);
```

## 2. SMTP-сервер (Mailpit)

```powershell
tools\mailpit\mailpit.exe
```

Письма видны на <http://localhost:8025>. Ничего настраивать не нужно: Mailpit принимает любую почту
на порту 1025 без авторизации.

## 3. Административные объекты JMS через asadmin

```powershell
$env:JAVA_HOME = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
$gf = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\glassfish7\glassfish"
& "$gf\bin\asadmin.bat" start-domain domain1

# фабрика соединений
& "$gf\bin\asadmin.bat" create-jms-resource --restype jakarta.jms.QueueConnectionFactory jms/ChangeLogFactory

# очередь журнала и тема оповещений
& "$gf\bin\asadmin.bat" create-jms-resource --restype jakarta.jms.Queue jms/AutoChangeLogQueue
& "$gf\bin\asadmin.bat" create-jms-resource --restype jakarta.jms.Topic jms/AutoNotificationTopic

# почтовая сессия
& "$gf\bin\asadmin.bat" create-mail-resource `
    --mailhost localhost --mailuser aks --from aks-noreply@autoservice.local `
    --property mail.smtp.port=1025 mail/aksMail
```

Проверка:

```powershell
& "$gf\bin\asadmin.bat" list-jms-resources
& "$gf\bin\asadmin.bat" list-mail-resources
```

### Выбор типа destination и почему он такой

* **Очередь** (`jms/AutoChangeLogQueue`) — для журналирования. Каждое событие должно быть обработано
  **ровно один раз**, поэтому точка-точка: одно сообщение — один потребитель (`ChangeLogMdb`).
* **Тема** (`jms/AutoNotificationTopic`) — для оповещений. Событие интересно нескольким подписчикам
  и допускает расширение (сейчас один `NotificationMdb`, завтра — SMS-шлюз или push), поэтому
  publish/subscribe.

## 4. Сборка и деплой

```powershell
$env:JAVA_HOME = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
tools\maven\bin\mvn.cmd -q clean package
& "$gf\bin\asadmin.bat" deploy --force=true --name autoservice-jms target\autoservice-jms.war
```

Приложение: <http://localhost:8080/autoservice-jms/>

> В одном домене GlassFish уже могут работать ПР1 (`autoservice`) и ПР4 (`autoservice-jms`).
> Они используют **разные** JMS-destination (`Auto*`), поэтому сообщения не смешиваются.

## 5. Формат сообщения

`ChangePublisher` отправляет `TextMessage` с JSON:

```json
{
  "operation": "UPDATE",
  "entity": "RepairOrder",
  "entityId": 9,
  "summary": "Заказ-наряд для Лада Гранта: DONE, стоимость 78000",
  "changedAt": "2026-12-06T16:44:11.512",
  "attributes": { "status": "DONE", "cost": "78000", "openedAt": "2026-12-06" }
}
```

* `ChangeLogMdb` проверяет, что пришёл именно `TextMessage`, и что в JSON есть `operation`,
  `entity` и `summary`; иначе сообщение отбрасывается с записью в лог сервера.
* `NotificationMdb` использует поле `attributes` для проверки условий уведомления.

## 6. Правила e-mail оповещений

| Событие | Причина письма |
|---|---|
| `DELETE` любой сущности | «удалена запись …» |
| `Car` + `CREATE` | «в справочник добавлен автомобиль» |
| `RepairOrder` со `status = DONE` | «заказ-наряд выполнен» |
| `RepairOrder` с `cost > 50 000` | «стоимость заказа-наряда выше 50000 руб.» |

Получатель — `service@autoservice.local`, тема `[АКС/Автосервис] <причина>`.

## 7. Проверка работы

1. Открыть <http://localhost:8025> (Mailpit) и <http://localhost:8080/autoservice-jms/>.
2. Добавить автомобиль → в `change_log` появляется строка `CREATE / Car`, в Mailpit — письмо
   «в справочник добавлен автомобиль».
3. Создать заказ-наряд со статусом `DONE` и стоимостью больше 50 000 → две записи в журнале
   (`CREATE / RepairOrder`) и два письма.
4. Удалить запись → строка `DELETE` в журнале и письмо «удалена запись …».

SQL для проверки журнала:

```powershell
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice `
    -c "select id, operation, entity_name, entity_id, summary, changed_at from change_log order by id;"
```

## Структура проекта

```
lab4-jms/
├── db/
│   ├── 01_schema.sql          схема cars / repair_orders
│   ├── 02_data.sql            тестовые данные
│   └── 03_changelog.sql       таблица change_log
├── pom.xml
└── src/main/
    ├── java/ru/ssau/aks/autoservice/
    │   ├── entity/            Car, RepairOrder, ChangeLog
    │   ├── service/           CarService, RepairOrderService, ChangePublisher
    │   ├── jms/               ChangeLogMdb, NotificationMdb
    │   └── web/               JSF-бины и конвертер
    ├── resources/META-INF/persistence.xml
    └── webapp/                JSF-страницы, CSS, web.xml, beans.xml
```

## Типовые проблемы

| Симптом | Причина / решение |
|---|---|
| `is not a known Entity type` | `ChangeLog` не указан в `persistence.xml` (там `exclude-unlisted-classes=true`). |
| В `change_log` пустой `entity_id` | Публикация до `em.flush()`: при `IDENTITY` идентификатор появляется только после flush. |
| Письма не приходят | Mailpit не запущен, либо `mail/aksMail` смотрит не на порт 1025 (`list-mail-resources`). |
| Записи чужого приложения в журнале | Оба приложения используют общее JNDI-имя destination — нужны раздельные `Auto*` / `Library*`. |
| `UnsupportedEncodingException` при отправке | Имя отправителя с кириллицей — передавать кодировку в `InternetAddress`. |
