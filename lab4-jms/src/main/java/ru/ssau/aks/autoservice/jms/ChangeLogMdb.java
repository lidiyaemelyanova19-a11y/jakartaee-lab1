package ru.ssau.aks.autoservice.jms;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.ssau.aks.autoservice.entity.ChangeLog;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MDB журнала изменений: читает очередь jms/AutoChangeLogQueue,
 * проверяет тип и структуру сообщения и пишет запись в таблицу change_log.
 */
@MessageDriven(name = "ChangeLogMdb", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "jms/AutoChangeLogQueue"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Queue"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ChangeLogMdb implements MessageListener {

    private static final Logger LOG = Logger.getLogger(ChangeLogMdb.class.getName());

    @PersistenceContext(unitName = "autoservicePU")
    private EntityManager em;

    @Override
    public void onMessage(Message message) {
        // 1. Проверка типа сообщения: ожидаем TextMessage, остальное — в лог и отбрасываем.
        if (!(message instanceof TextMessage textMessage)) {
            LOG.warning("Журнал: неожиданный тип сообщения " + message.getClass().getName());
            return;
        }

        try {
            JsonObject json = parse(textMessage.getText());

            // 2. Проверка структуры: обязательные поля должны присутствовать.
            if (!json.containsKey("operation") || !json.containsKey("entity") || !json.containsKey("summary")) {
                LOG.warning("Журнал: в сообщении нет обязательных полей: " + textMessage.getText());
                return;
            }

            ChangeLog entry = new ChangeLog();
            entry.setOperation(json.getString("operation"));
            entry.setEntityName(json.getString("entity"));
            entry.setEntityId(json.getInt("entityId", 0) == 0 ? null : (long) json.getInt("entityId"));
            entry.setSummary(json.getString("summary"));
            entry.setChangedAt(LocalDateTime.now());

            // 3. Запись в журнал (транзакция MDB, CMT).
            em.persist(entry);
            LOG.info("Журнал: " + entry);
        } catch (JMSException e) {
            LOG.log(Level.SEVERE, "Журнал: не удалось прочитать сообщение", e);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Журнал: некорректное сообщение, пропущено", e);
        }
    }

    private JsonObject parse(String payload) {
        try (JsonReader reader = Json.createReader(new StringReader(payload))) {
            return reader.readObject();
        }
    }
}
