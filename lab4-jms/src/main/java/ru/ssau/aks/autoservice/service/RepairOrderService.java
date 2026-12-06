package ru.ssau.aks.autoservice.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.ssau.aks.autoservice.entity.RepairOrder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Бизнес-слой: сессионный Stateless EJB для работы с заказ-нарядами.
 * Любое изменение публикуется в JMS (журнал + оповещения).
 */
@Stateless
public class RepairOrderService {

    @PersistenceContext(unitName = "autoservicePU")
    private EntityManager em;

    @EJB
    private ChangePublisher publisher;

    public List<RepairOrder> findAll() {
        return em.createNamedQuery("RepairOrder.findAll", RepairOrder.class).getResultList();
    }

    public RepairOrder findById(Long id) {
        return id == null ? null : em.find(RepairOrder.class, id);
    }

    public RepairOrder save(RepairOrder order) {
        boolean created = order.getId() == null;
        RepairOrder saved = created ? persist(order) : em.merge(order);

        Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("status", saved.getStatus());
        attributes.put("cost", saved.getCost() == null ? "" : saved.getCost().toPlainString());
        attributes.put("openedAt", saved.getOpenedAt() == null ? "" : saved.getOpenedAt().toString());
        String carInfo = saved.getCar() == null ? "без автомобиля"
                : saved.getCar().getBrand() + " " + saved.getCar().getModel();

        publisher.publish(created ? "CREATE" : "UPDATE", "RepairOrder", saved.getId(),
                "Заказ-наряд для " + carInfo + ": " + saved.getStatus()
                        + ", стоимость " + attributes.get("cost"),
                attributes);
        return saved;
    }

    public void delete(Long id) {
        RepairOrder order = findById(id);
        if (order == null) {
            return;
        }
        String carInfo = order.getCar() == null ? "без автомобиля"
                : order.getCar().getBrand() + " " + order.getCar().getModel();
        String summary = "Удалён заказ-наряд #" + order.getId() + " (" + carInfo + ")";
        em.remove(order);
        publisher.publish("DELETE", "RepairOrder", id, summary, Map.of());
    }

    public long count() {
        return em.createQuery("select count(o) from RepairOrder o", Long.class).getSingleResult();
    }

    private RepairOrder persist(RepairOrder order) {
        em.persist(order);
        em.flush(); // при IDENTITY идентификатор выдаётся вставкой — нужен до публикации события
        return order;
    }
}
