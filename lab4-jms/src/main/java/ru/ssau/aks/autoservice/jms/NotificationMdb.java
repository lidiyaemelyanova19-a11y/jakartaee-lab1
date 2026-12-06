package ru.ssau.aks.autoservice.jms;

import jakarta.annotation.Resource;
import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * MDB оповещений: подписан на тему jms/AutoNotificationTopic,
 * проверяет события по правилам и отправляет письмо через JavaMail.
 *
 * Правила уведомления (выбраны как «значимые события»):
 * 1. удаление любой записи — всегда;
 * 2. заказ-наряд переведён в статус DONE;
 * 3. стоимость заказа-наряда превысила 50 000 руб.;
 * 4. автомобиль добавлен в справочник (CREATE).
 */
@MessageDriven(name = "NotificationMdb", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "jms/AutoNotificationTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge")
})
public class NotificationMdb implements MessageListener {

    private static final Logger LOG = Logger.getLogger(NotificationMdb.class.getName());

    private static final String RECIPIENT = "service@autoservice.local";
    private static final BigDecimal COST_THRESHOLD = new BigDecimal("50000");

    @Resource(lookup = "mail/aksMail")
    private Session mailSession;

    @Override
    public void onMessage(Message message) {
        if (!(message instanceof TextMessage textMessage)) {
            LOG.warning("Оповещения: неожиданный тип сообщения " + message.getClass().getName());
            return;
        }

        try {
            JsonObject json;
            try (JsonReader reader = Json.createReader(new StringReader(textMessage.getText()))) {
                json = reader.readObject();
            }

            if (!json.containsKey("operation") || !json.containsKey("entity") || !json.containsKey("summary")) {
                LOG.warning("Оповещения: некорректная структура сообщения: " + textMessage.getText());
                return;
            }

            String reason = evaluate(json);
            if (reason == null) {
                LOG.fine("Оповещения: событие не требует письма: " + json);
                return;
            }

            sendEmail(reason, json);
            LOG.info("Оповещения: письмо отправлено (" + reason + ")");
        } catch (JMSException | MessagingException | UnsupportedEncodingException e) {
            LOG.log(Level.SEVERE, "Оповещения: не удалось обработать сообщение", e);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Оповещения: некорректное сообщение, пропущено", e);
        }
    }

    /** Возвращает причину уведомления или null, если письмо не требуется. */
    private String evaluate(JsonObject json) {
        String operation = json.getString("operation");
        String entity = json.getString("entity");
        JsonObject attributes = json.getJsonObject("attributes");

        if ("DELETE".equals(operation)) {
            return "удалена запись " + entity;
        }
        if ("Car".equals(entity) && "CREATE".equals(operation)) {
            return "в справочник добавлен автомобиль";
        }
        if ("RepairOrder".equals(entity) && attributes != null) {
            if ("DONE".equals(attributes.getString("status", ""))) {
                return "заказ-наряд выполнен";
            }
            String cost = attributes.getString("cost", "");
            if (!cost.isBlank() && new BigDecimal(cost).compareTo(COST_THRESHOLD) > 0) {
                return "стоимость заказа-наряда выше " + COST_THRESHOLD + " руб.";
            }
        }
        return null;
    }

    private void sendEmail(String reason, JsonObject json) throws MessagingException, UnsupportedEncodingException {
        MimeMessage mail = new MimeMessage(mailSession);
        mail.setFrom(new InternetAddress("aks-noreply@autoservice.local", "АКС Автосервис"));
        mail.setRecipients(RecipientType.TO, InternetAddress.parse(RECIPIENT));
        mail.setSubject("[АКС/Автосервис] " + reason, "UTF-8");

        JsonObject attributes = json.getJsonObject("attributes");
        StringBuilder body = new StringBuilder();
        body.append("Причина уведомления: ").append(reason).append('\n')
            .append("Операция: ").append(json.getString("operation")).append('\n')
            .append("Сущность: ").append(json.getString("entity"))
            .append(" #").append(json.getInt("entityId", 0)).append('\n')
            .append("Описание: ").append(json.getString("summary")).append('\n')
            .append("Время события: ").append(json.getString("changedAt", LocalDateTime.now().toString())).append('\n');
        if (attributes != null) {
            body.append('\n').append("Атрибуты:\n");
            attributes.forEach((key, value) -> body.append("  ").append(key).append(" = ").append(value).append('\n'));
        }
        body.append('\n').append("Письмо отправлено автоматически приложением АКС (ПР4, JMS).");

        mail.setText(body.toString(), "UTF-8");
        Transport.send(mail);
    }
}
