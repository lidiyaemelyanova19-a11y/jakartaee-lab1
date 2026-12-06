package ru.ssau.aks.autoservice.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ru.ssau.aks.autoservice.entity.Car;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Бизнес-слой: сессионный Stateless EJB для работы с автомобилями.
 * Транзакции управляются контейнером (CMT, REQUIRED по умолчанию).
 * Любое изменение публикуется в JMS (журнал + оповещения).
 */
@Stateless
public class CarService {

    @PersistenceContext(unitName = "autoservicePU")
    private EntityManager em;

    @EJB
    private ChangePublisher publisher;

    public List<Car> findAll() {
        return em.createNamedQuery("Car.findAll", Car.class).getResultList();
    }

    public Car findById(Long id) {
        return id == null ? null : em.find(Car.class, id);
    }

    public Car save(Car car) {
        boolean created = car.getId() == null;
        Car saved = created ? persist(car) : em.merge(car);

        Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("brand", saved.getBrand());
        attributes.put("model", saved.getModel());
        attributes.put("plate", saved.getPlate());
        attributes.put("year", saved.getYear() == null ? "" : saved.getYear().toString());

        publisher.publish(created ? "CREATE" : "UPDATE", "Car", saved.getId(),
                "Автомобиль " + saved.getBrand() + " " + saved.getModel() + ", госномер " + saved.getPlate(),
                attributes);
        return saved;
    }

    public void delete(Long id) {
        Car car = findById(id);
        if (car == null) {
            return;
        }
        String summary = "Удалён автомобиль " + car.getBrand() + " " + car.getModel()
                + ", госномер " + car.getPlate();

        Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("brand", car.getBrand());
        attributes.put("model", car.getModel());
        attributes.put("plate", car.getPlate());

        em.remove(car);
        publisher.publish("DELETE", "Car", id, summary, attributes);
    }

    public long count() {
        return em.createQuery("select count(c) from Car c", Long.class).getSingleResult();
    }

    private Car persist(Car car) {
        em.persist(car);
        em.flush(); // при IDENTITY идентификатор выдаётся вставкой — нужен до публикации события
        return car;
    }
}
