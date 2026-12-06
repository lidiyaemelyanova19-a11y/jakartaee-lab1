package ru.ssau.aks.autoservice.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.ssau.aks.autoservice.entity.RepairOrder;

import java.util.List;

/**
 * Бизнес-слой: сессионный Stateless EJB для работы с заказ-нарядами.
 */
@Stateless
public class RepairOrderService {

    @PersistenceContext(unitName = "autoservicePU")
    private EntityManager em;

    public List<RepairOrder> findAll() {
        return em.createNamedQuery("RepairOrder.findAll", RepairOrder.class).getResultList();
    }

    public RepairOrder findById(Long id) {
        return id == null ? null : em.find(RepairOrder.class, id);
    }

    public RepairOrder save(RepairOrder order) {
        if (order.getId() == null) {
            em.persist(order);
            return order;
        }
        return em.merge(order);
    }

    public void delete(Long id) {
        RepairOrder order = findById(id);
        if (order != null) {
            em.remove(order);
        }
    }

    public long count() {
        return em.createQuery("select count(o) from RepairOrder o", Long.class).getSingleResult();
    }
}
