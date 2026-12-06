package ru.ssau.aks.autoservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ssau.aks.autoservice.entity.Car;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, Long> {

    List<Car> findAllByOrderByBrandAscModelAsc();

    Optional<Car> findByPlate(String plate);
}
