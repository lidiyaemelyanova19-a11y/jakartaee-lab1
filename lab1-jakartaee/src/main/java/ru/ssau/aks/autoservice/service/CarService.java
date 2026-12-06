package ru.ssau.aks.autoservice.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.ssau.aks.autoservice.entity.Car;

import java.util.List;

/**
 * Бизнес-слой: сессионный Stateless EJB для работы с автомобилями.
 * Транзакции управляются контейнером (CMT, REQUIRED по умолчанию).
 */
@Stateless
public class CarService {

    @PersistenceContext(unitName = "autoservicePU")
    private EntityManager em;

    public List<Car> findAll() {
        return em.createNamedQuery("Car.findAll", Car.class).getResultList();
    }

    public Car findById(Long id) {
        return id == null ? null : em.find(Car.class, id);
    }

    public Car save(Car car) {
        if (car.getId() == null) {
            em.persist(car);
            return car;
        }
        return em.merge(car);
    }

    public void delete(Long id) {
        Car car = findById(id);
        if (car != null) {
            em.remove(car);
        }
    }

    public long count() {
        return em.createQuery("select count(c) from Car c", Long.class).getSingleResult();
    }
}
