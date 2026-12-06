# Практическая работа №1 - Jakarta EE (автосервис)
# Выполнили студенты гр. 6131 , Емельянова Лидия и Шпренгель Филипп

Приложение "Автосервис" с типовой трёхслойной архитектурой:

| Слой | Технология | Где лежит |
|---|---|---|
| Данные | JPA (EclipseLink) + PostgreSQL | `src/main/java/ru/ssau/aks/autoservice/entity` |
| Бизнес-логика | сессионные `@Stateless` EJB | `src/main/java/ru/ssau/aks/autoservice/service` |
| Представление | Jakarta Server Faces 4.0 + CDI-бины | `src/main/webapp`, `.../web` |

Сервер приложений - **GlassFish 7.1.1**, деплой выполняется **из командной строки (`asadmin`)**, без IDE.

## Стек и версии

- JDK **21** (Temurin 21.0.13.1).
- GlassFish **7.1.1** (Jakarta EE 10).
- PostgreSQL **17**, порт **5433**, пользователь `postgres` / пароль `postgres`.
- Maven **3.9.9** (сборка WAR).

Все инструменты лежат в репозитории: `tools/jdk21`, `tools/glassfish7`, `tools/maven`, СУБД - в `%LOCALAPPDATA%\aks2026\pgsql`.

## 1. Запуск СУБД

```powershell
$rt = "$env:LOCALAPPDATA\aks2026"
& "$rt\pgsql\bin\pg_ctl.exe" -D "$rt\pgdata" -o "-p 5433" -l "$rt\pg.log" -w start
```

Создание баз (один раз):

```powershell
& "$rt\pgsql\bin\createdb.exe" -p 5433 -U postgres autoservice
& "$rt\pgsql\bin\createdb.exe" -p 5433 -U postgres library
```

Схема и данные:

```powershell
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/01_schema.sql
& "$rt\pgsql\bin\psql.exe" -h localhost -p 5433 -U postgres -d autoservice -f db/02_data.sql
```

## 2. Запуск GlassFish

```powershell
$env:JAVA_HOME = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
$gf = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\glassfish7\glassfish"
& "$gf\bin\asadmin.bat" start-domain domain1
```

Консоль администратора: <http://localhost:4848> (логин `admin`, пароль пустой).

Драйвер PostgreSQL должен быть виден серверу:

```powershell
Copy-Item tools\..\labs\philipp\lab1-jakartaee\target\autoservice\WEB-INF\lib\postgresql-42.7.4.jar `
          "$gf\domains\domain1\lib\ext\" -Force
```

(либо проще - положить `postgresql-42.7.4.jar` в `glassfish/domains/domain1/lib/` до запуска домена).

## 3. Настройка JDBC через asadmin

```powershell
& "$gf\bin\asadmin.bat" create-jdbc-connection-pool `
    --datasourceclassname org.postgresql.ds.PGSimpleDataSource `
    --restype javax.sql.DataSource `
    --property user=postgres:password=postgres:serverName=localhost:portNumber=5433:databaseName=autoservice `
    autoservicePool

& "$gf\bin\asadmin.bat" create-jdbc-resource --connectionpoolid autoservicePool jdbc/autoserviceDS

& "$gf\bin\asadmin.bat" ping-connection-pool autoservicePool
```

Аналогично в консоли администратора:
*Resources → JDBC → JDBC Connection Pools → New*, затем *JDBC Resources → New* с JNDI-именем `jdbc/autoserviceDS`.

## 4. Сборка и деплой (без IDE)

```powershell
$env:JAVA_HOME = "C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
tools\maven\bin\mvn.cmd -q clean package
& "$gf\bin\asadmin.bat" deploy --force=true --name autoservice target\autoservice.war
```

Проверка:

```powershell
& "$gf\bin\asadmin.bat" list-applications
```

Приложение: <http://localhost:8080/autoservice/>

Остановка домена: `asadmin stop-domain domain1`.

## 5. Что показывает приложение

- **Автомобили** (`/cars.xhtml`) - список, добавление, редактирование, удаление (CRUD).
- **Заказ-наряды** (`/orders.xhtml`) - CRUD, выбор автомобиля из справочника, статусы, даты, стоимость.

## Структура проекта

```
lab1-jakartaee/
├── db/                        SQL-скрипты схемы и данных
├── pom.xml
└── src/main/
    ├── java/ru/ssau/aks/autoservice/
    │   ├── entity/            Car, RepairOrder (JPA)
    │   ├── service/           CarService, RepairOrderService (@Stateless EJB)
    │   └── web/               CarBean, RepairOrderBean, LocalDateConverter (JSF/CDI)
    ├── resources/META-INF/persistence.xml
    └── webapp/                JSF-страницы, CSS, web.xml, beans.xml
```

## Типовые проблемы

| Симптом | Причина / решение |
|---|---|
| `UnsupportedClassVersionError` при старте домена | GlassFish запущен на JDK 24 — задать `JAVA_HOME` на `tools/jdk21`. |
| `No suitable driver` / `Connection refused` | Не скопирован драйвер PostgreSQL в `domains/domain1/lib`, либо СУБД не запущена на порту 5433. |
| `invalid byte sequence for encoding "UTF8"` при `initdb` | Путь к `initdb` содержит кириллицу — использовать ASCII-путь (`%LOCALAPPDATA%\aks2026`). |
| Пул не пингуется | Проверить `serverName=localhost`, `portNumber=5433`, `databaseName=autoservice`, пароль `postgres`. |
