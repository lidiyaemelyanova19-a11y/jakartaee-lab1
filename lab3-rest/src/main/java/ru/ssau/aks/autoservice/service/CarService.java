package ru.ssau.aks.autoservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.repository.CarRepository;

import java.util.List;

/**
 * Бизнес-слой на Spring-бинах: та же ответственность, что у Stateless EJB в ПР1.
 */
@Service
@Transactional(readOnly = true)
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public List<Car> findAll() {
        return carRepository.findAllByOrderByBrandAscModelAsc();
    }

    public Car findById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Автомобиль не найден: id=" + id));
    }

    public long count() {
        return carRepository.count();
    }

    @Transactional
    public Car save(Car car) {
        return carRepository.save(car);
    }

    @Transactional
    public void delete(Long id) {
        carRepository.deleteById(id);
    }
}
