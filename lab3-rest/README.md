# Практическая работа №3. REST API (автосервис)

Приложение ПР2, дополненное REST-слоем. Один и тот же ресурс отдаётся и в JSON, и в XML;
XML-ответы содержат инструкцию `<?xml-stylesheet?>`, поэтому браузер сам преобразует их
в HTML средствами XSLT.

## Стек

| Компонент | Версия |
|---|---|
| JDK | 21 (Temurin) |
| Spring Boot | 3.3.5 |
| Spring MVC + Jackson XML | `jackson-dataformat-xml` |
| PostgreSQL | 17, порт 5433, БД `autoservice` |
| Сборка | Maven 3.9.9 |
| Порт приложения | **8083** |

Слой данных и бизнес-слой переиспользованы из ПР2 без изменений (JPA-сущности `Car`,
`RepairOrder`, `@Service`-бины). Добавлен только пакет `api`.

## Запуск

```powershell
$env:JAVA_HOME="C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\jdk21"
$env:Path="$env:JAVA_HOME\bin;C:\Users\mrsvo\Desktop\Stud\АКС_2026\tools\maven\bin;$env:Path"

# БД должна быть поднята на порту 5433 (см. корневой README проекта)
mvn clean package -DskipTests
java -jar target\autoservice-rest.jar
```

Приложение: <http://localhost:8083/api/cars>

## Ресурсы

| Метод | URL | Назначение | Форматы |
|---|---|---|---|
| GET | `/api/cars` | список автомобилей | JSON, XML |
| GET | `/api/cars/{id}` | один автомобиль | JSON, XML |
| POST | `/api/cars` | создать автомобиль | JSON, XML → JSON, XML |
| PUT | `/api/cars/{id}` | изменить автомобиль | JSON, XML → JSON, XML |
| DELETE | `/api/cars/{id}` | удалить автомобиль | — |
| GET | `/api/orders` | список заказ-нарядов | JSON, XML |
| GET | `/api/orders?carId={id}` | наряды конкретного автомобиля | JSON, XML |
| GET | `/api/orders/{id}` | один заказ-наряд | JSON, XML |
| POST | `/api/orders` | создать заказ-наряд | JSON, XML → JSON, XML |
| PUT | `/api/orders/{id}` | изменить заказ-наряд | JSON, XML → JSON, XML |
| DELETE | `/api/orders/{id}` | удалить заказ-наряд | — |

Коды ответов: `200` — чтение/изменение, `201` — создание, `204` — удаление,
`404` — объект не найден, `409` — конфликт бизнес-правила.

## Выбор формата

Формат определяется двумя способами:

1. заголовком `Accept` (стандартная согласованность содержимого):

```powershell
curl.exe -H "Accept: application/json" http://localhost:8083/api/cars
curl.exe -H "Accept: application/xml"  http://localhost:8083/api/cars
```

2. параметром запроса `?format=json` или `?format=xml` — удобно для демонстрации в браузере:

```text
http://localhost:8083/api/cars?format=json
http://localhost:8083/api/cars?format=xml
```

## XML и XSL-преобразование

XML-ответ начинается с инструкции обработки:

```xml
<?xml-stylesheet type="text/xsl" href="/xsl/cars.xsl"?>
<cars>
  <car>
    <id>1</id>
    <vin>XTA21150053981234</vin>
    <brand>Lada</brand>
    <model>Vesta</model>
    <plate>А123ВС163</plate>
    <year>2019</year>
    <ownerName>Иванов Иван Иванович</ownerName>
  </car>
</cars>
```

Инструкцию добавляет `api/XmlStylesheetHttpMessageConverter` — наследник стандартного
`MappingJackson2XmlHttpMessageConverter`, который вставляет `<?xml-stylesheet?>` в тело
ответа и подбирает таблицу стилей по типу объекта (`cars.xsl` или `orders.xsl`).

Файлы преобразований лежат в `src/main/resources/static/xsl/`:

- `cars.xsl` — таблица автомобилей (ссылки на карточку и на наряды автомобиля);
- `orders.xsl` — таблица заказ-нарядов (ссылка на карточку автомобиля).

Если открыть `/api/cars?format=xml` в браузере, он применит XSLT и покажет HTML-таблицу
с навигацией: из списка автомобилей → к нарядам этого автомобиля → обратно к автомобилю.

## Примеры запросов

Создание автомобиля в JSON:

```powershell
curl.exe -X POST http://localhost:8083/api/cars?format=json `
  -H "Content-Type: application/json" `
  -d '{"vin":"XTA21150053981234","brand":"Lada","model":"Vesta","plate":"А123ВС163","year":2019,"ownerName":"Иванов Иван Иванович"}'
```

Создание заказ-наряда в XML:

```powershell
curl.exe -X POST http://localhost:8083/api/orders?format=xml `
  -H "Content-Type: application/xml" `
  -d "<?xml version='1.0' encoding='UTF-8'?><order><car><id>1</id></car><description>Замена масла</description><status>NEW</status><openedAt>2026-12-06</openedAt><cost>2500.00</cost></order>"
```

Удаление:

```powershell
curl.exe -X DELETE http://localhost:8083/api/cars/7
```

## Структура

```
lab3-rest/
├── pom.xml
├── db/01_schema.sql, db/02_data.sql      # схема и данные (из ПР1/ПР2)
└── src/main/
    ├── java/ru/ssau/aks/autoservice/
    │   ├── entity/                        # JPA-сущности (из ПР2)
    │   ├── repository/                    # Spring Data (из ПР2)
    │   ├── service/                       # бизнес-слой (из ПР2)
    │   ├── web/                           # HTML-интерфейс Thymeleaf (из ПР2)
    │   └── api/                           # НОВОЕ: REST-слой
    │       ├── CarsApi.java
    │       ├── OrdersApi.java
    │       ├── ApiExceptionHandler.java
    │       ├── WebConfig.java
    │       ├── XmlStylesheetHttpMessageConverter.java
    │       └── dto/CarList.java, dto/OrderList.java
    └── resources/
        ├── application.properties
        ├── static/xsl/cars.xsl, orders.xsl # XSLT-преобразования
        └── templates/                      # Thymeleaf-шаблоны (из ПР2)
```

## Отличия от ПР2

| Аспект | ПР2 | ПР3 |
|---|---|---|
| Слой представления | серверный HTML (Thymeleaf), POST-формы | REST + XSLT на стороне клиента |
| Формат данных | HTML | JSON и XML |
| Маршрутизация | контроллеры возвращают имена шаблонов | `@RestController` возвращает объекты |
| Навигация | ссылки внутри HTML | гиперссылки внутри XSLT |
| Обработка ошибок | редирект с flash-сообщением | коды HTTP 404/409 + JSON-тело |

## Типовые проблемы

- **406 Not Acceptable** — клиент требует `text/html` для `/api/...`. Используйте
  `?format=json|xml` или заголовок `Accept`.
- **XML без декларации** — Jackson не пишет `<?xml ...?>`; это допустимо, кодировка
  по умолчанию UTF-8. Инструкция `<?xml-stylesheet?>` стоит первой строкой и корректна.
- **Рекурсия JSON** — у `Car.orders` стоит `@JsonIgnore`: навигация выполняется
  отдельным запросом `/api/orders?carId=...`, а не вложенным списком.
