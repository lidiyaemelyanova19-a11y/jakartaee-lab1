# Практическая работа №2 — Spring Framework (автосервис)

То же приложение «Автосервис», что и в ПР1, но реализованное на **Spring Framework**
(Spring Boot 3.3.5). Предметная область и модель данных сохранены, поэтому SQL-скрипты
и база `autoservice` переиспользуются без изменений.

| Слой | Технология ПР1 | Технология ПР2 | Где лежит |
|---|---|---|---|
| Данные | JPA (EclipseLink) | JPA (**Hibernate**) + Spring Data JPA | `src/main/java/ru/ssau/aks/autoservice/entity`, `.../repository` |
| Бизнес-логика | `@Stateless` EJB | Spring-бины (`@Service`, `@Transactional`) | `.../service` |
| Представление | JSF 4 | **Spring MVC** + Thymeleaf | `.../web`, `src/main/resources/templates` |

## Стек и версии

- JDK **21** (`tools/jdk21`).
- Spring Boot **3.3.5** (Spring Framework 6, Hibernate 6).
- PostgreSQL **17**, порт **5433**, БД `autoservice`, пользователь `postgres` / пароль `postgres`.
- Maven **3.9.9** (`tools/maven`).
- Встроенный Tomcat, порт **8081**.

## 1. Подготовка БД

Схема и данные — те же, что в ПР1 (`db/01_schema.sql`, `db/02_data.sql`):

```powershell
$rt = "$env:LOCALAPPDATA\aks2026"
& "$rt\pgsql\bin\pg_ctl.exe" -D "$rt\pgdata" -o "-p 5433" -l "$rt\pg.log" -w start
& "$rt\pgsql\bin\createdb.exe" -p 5433 -U postgres autoservice
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/01_schema.sql
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/02_data.sql
```

Параметры подключения заданы в `src/main/resources/application.properties`.
Схему создают скрипты, поэтому `spring.jpa.hibernate.ddl-auto=none`.

## 2. Сборка и запуск

```powershell
$env:JAVA_HOME = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
tools\maven\bin\mvn.cmd -q clean package -DskipTests
& "$env:JAVA_HOME\bin\java.exe" -jar target\autoservice-spring.jar
```

Приложение: <http://localhost:8081/>

## 3. Что показывает приложение

- **Автомобили** (`/cars`) — CRUD по справочнику: VIN, марка, модель, госномер, год, владелец.
- **Заказ-наряды** (`/orders`) — CRUD по нарядам: автомобиль, описание работ, статус
  (NEW / IN_PROGRESS / DONE / CANCELLED), даты открытия и закрытия, стоимость.

## 4. Отличия реализации от ПР1

| Аспект | ПР1 (Jakarta EE) | ПР2 (Spring) |
|---|---|---|
| Контейнер | GlassFish 7, деплой WAR через `asadmin` | встроенный Tomcat, запуск `java -jar` |
| Доступ к данным | `EntityManager` + `@NamedQuery` | Spring Data-репозитории + JPQL в `@Query` |
| Транзакции | управляются EJB-контейнером | `@Transactional` (декларативно) |
| Внедрение зависимостей | `@EJB`, CDI `@Named` | конструкторная инъекция Spring |
| Представление | JSF (XHTML, бины) | Spring MVC (контроллеры) + Thymeleaf |

## Структура проекта

```
lab2-spring/
├── db/                                 SQL-скрипты схемы и данных (общие с ПР1)
├── pom.xml
└── src/main/
    ├── java/ru/ssau/aks/autoservice/
    │   ├── AutoServiceApplication.java точка входа Spring Boot
    │   ├── entity/                     Car, RepairOrder (JPA/Hibernate)
    │   ├── repository/                 CarRepository, RepairOrderRepository (Spring Data)
    │   ├── service/                    CarService, RepairOrderService (@Service, @Transactional)
    │   └── web/                        HomeController, CarController, RepairOrderController
    └── resources/
        ├── application.properties
        ├── templates/                  index, cars, orders, fragments/common (Thymeleaf)
        └── static/css/app.css
```

## Типовые проблемы

| Симптом | Причина / решение |
|---|---|
| `Connection refused` при старте | PostgreSQL не запущен или не на порту 5433. |
| `Port 8081 was already in use` | Приложение уже запущено — остановить старый процесс. |
| `column ... does not exist` | Не выполнены `db/01_schema.sql` и `db/02_data.sql`. |
