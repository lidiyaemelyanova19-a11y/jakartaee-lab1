package ru.ssau.aks.autoservice.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import jakarta.jms.Topic;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Отправляет сообщения о любом изменении сущностей в два места:
 * <ul>
 *   <li>очередь jms/AutoChangeLogQueue — журналирование в таблицу change_log (point-to-point, ровно один потребитель);</li>
 *   <li>тема jms/AutoNotificationTopic — оповещения по подписке (publish/subscribe, сообщение получают все подписчики).</li>
 * </ul>
 * Выбор типа destination осознанный: журнал должен обрабатываться один раз, а уведомлений
 * в перспективе может быть несколько (почта, Telegram, webhook), поэтому тема.
 *
 * JMSContext внедряется контейнером: в транзакционном EJB отправка входит в ту же
 * JTA-транзакцию, что и изменение в БД (при откате сообщение не уйдёт).
 *
 * Сообщение — TextMessage с JSON, структуру проверяют MDB-слушатели.
 */
@Stateless
public class ChangePublisher {

    @Inject
    private JMSContext context;

    @Resource(lookup = "jms/AutoChangeLogQueue")
    private Queue changeLogQueue;

    @Resource(lookup = "jms/AutoNotificationTopic")
    private Topic notificationTopic;

    public void publish(String operation, String entityName, Long entityId,
                        String summary, Map<String, String> attributes) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("operation", operation)
                .add("entity", entityName)
                .add("entityId", entityId == null ? 0L : entityId)
                .add("summary", summary)
                .add("changedAt", LocalDateTime.now().toString());

        JsonObjectBuilder attrs = Json.createObjectBuilder();
        if (attributes != null) {
            attributes.forEach((key, value) -> attrs.add(key, value == null ? "" : value));
        }
        builder.add("attributes", attrs);

        String payload = builder.build().toString();

        // Журнал: очередь, один потребитель — MDB журналирования.
        context.createProducer().send(changeLogQueue, payload);
        // Оповещения: тема, сообщение доходит до всех подписчиков.
        context.createProducer().send(notificationTopic, payload);
    }
}
