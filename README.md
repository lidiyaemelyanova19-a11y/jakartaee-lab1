# АКС 2026 — практические работы 1–4

Дисциплина «Архитектура корпоративных систем». Совместная работа: Шпренгель Ф. Ю., Емельянова Л. С., группа 6131-010402D.

Предметная область — автосервис: справочник автомобилей (`cars`) и заказы-наряды на ремонт (`repair_orders`).

## Структура репозитория

| Каталог | Практика | Технологии |
|---|---|---|
| `lab1-jakartaee/` | №1. Приложение с типовой архитектурой JakartaEE | JSF 4, сессионные EJB, JPA (EclipseLink), GlassFish 7, PostgreSQL |
| `lab2-spring/` | №2. Приложение на Spring | Spring Boot 3.3, Spring Data JPA / Hibernate, Spring MVC, Thymeleaf |
| `lab3-rest/` | №3. RESTful веб-сервис | Spring REST, JSON + XML, XSLT, `<?xml-stylesheet?>` в ответах |
| `lab4-jms/` | №4. Java Message Service | JMS (GlassFish OpenMQ), MDB, журнал `change_log`, JavaMail |

Каждый каталог — самостоятельный Maven-проект со своим `README.md`, `pom.xml` и скриптами БД в `db/`.

## Что нужно для запуска

- **JDK 21** (`JAVA_HOME` должен указывать на него; JDK 24 с GlassFish 7 не работает)
- **Maven 3.9+**
- **PostgreSQL** (в примерах — порт 5433, пользователь/пароль `postgres`/`postgres`)
- **GlassFish 7.1** — для практик №1 и №4
- **SMTP-сервер** — для практики №4 (подойдёт Mailpit: SMTP 1025, веб-интерфейс 8025)

## База данных

```bash
psql -p 5433 -U postgres -c "CREATE DATABASE autoservice;"
psql -p 5433 -U postgres -d autoservice -f db/01_schema.sql
psql -p 5433 -U postgres -d autoservice -f db/02_data.sql
```

Для практики №4 дополнительно создаётся таблица журнала:

```bash
psql -p 5433 -U postgres -d autoservice -f lab4-jms/db/03_changelog.sql
```

## Сборка и запуск

### Практика №1 — JakartaEE

```bash
cd lab1-jakartaee
mvn clean package
asadmin deploy --force=true --name autoservice target/autoservice.war
```

Приложение: http://localhost:8080/autoservice/, консоль администратора: http://localhost:4848 (порт 8080 — сервер приложений; приложение разворачивается через `asadmin`, а не из IDE).

### Практика №2 — Spring

```bash
cd lab2-spring
mvn clean package
java -jar target/autoservice-spring.jar
```

Приложение: http://localhost:8081/

### Практика №3 — REST

```bash
cd lab3-rest
mvn clean package
java -jar target/autoservice-rest.jar
```

API: http://localhost:8083/api/cars (JSON по умолчанию), `?format=xml` — XML с XSL-преобразованием, статические XSL — `/xsl/cars.xsl`, `/xsl/orders.xsl`.

### Практика №4 — JMS

```bash
cd lab4-jms
mvn clean package
asadmin deploy --force=true --name autoservice-jms target/autoservice-jms.war
```

Перед деплоем на сервере создаются админ-объекты JMS (очередь `jms/AutoChangeLogQueue`, тема `jms/AutoNotificationTopic`), фабрика соединений `jms/ChangeLogFactory` и почтовый ресурс `mail/aksMail` — точные команды `asadmin` в `lab4-jms/README.md`.

Приложение: http://localhost:8080/autoservice-jms/ — любое изменение данных попадает в таблицу `change_log` и, если событие подходит под правила, отправляется письмо.

## Порты

| Что | Адрес |
|---|---|
| GlassFish, консоль администратора | http://localhost:4848 |
| ПР1 — JakartaEE | http://localhost:8080/autoservice/ |
| ПР2 — Spring | http://localhost:8081/ |
| ПР3 — REST | http://localhost:8083/api/cars |
| ПР4 — JMS | http://localhost:8080/autoservice-jms/ |
| PostgreSQL | localhost:5433 |

## Замечания по окружению

- `web.xml` и `persistence.xml` для GlassFish 7.1 указываются без `schemaLocation` — иначе сборка падает на валидации схем.
- После изменения схемы или данных БД домен GlassFish нужно перезапустить: EclipseLink держит кэш второго уровня и отдаёт старые значения.
- Перед пересборкой war-файла остановите домен, иначе Maven не сможет перезаписать `target/`.
