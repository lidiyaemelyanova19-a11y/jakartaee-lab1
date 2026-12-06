package ru.ssau.aks.autoservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.aks.autoservice.entity.RepairOrder;
import ru.ssau.aks.autoservice.repository.RepairOrderRepository;

import java.util.List;

/**
 * Бизнес-слой: работа с заказ-нарядами.
 */
@Service
@Transactional(readOnly = true)
public class RepairOrderService {

    private final RepairOrderRepository orderRepository;

    public RepairOrderService(RepairOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<RepairOrder> findAll() {
        return orderRepository.findAllWithCar();
    }

    public List<RepairOrder> findByCar(Long carId) {
        return orderRepository.findByCarIdOrderByOpenedAtDesc(carId);
    }

    public RepairOrder findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ-наряд не найден: id=" + id));
    }

    public long count() {
        return orderRepository.count();
    }

    @Transactional
    public RepairOrder save(RepairOrder order) {
        return orderRepository.save(order);
    }

    @Transactional
    public void delete(Long id) {
        orderRepository.deleteById(id);
    }
}
