package ru.ssau.aks.autoservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ssau.aks.autoservice.entity.RepairOrder;

import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {

    @Query("select o from RepairOrder o join fetch o.car order by o.openedAt desc")
    List<RepairOrder> findAllWithCar();

    List<RepairOrder> findByCarIdOrderByOpenedAtDesc(Long carId);
}
