package ru.ssau.aks.autoservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Сущность "Автомобиль" — элемент слоя данных (Java Bean + JPA).
 * В XML сериализуется как корневой элемент &lt;car&gt;.
 */
@Entity
@Table(name = "cars")
@JacksonXmlRootElement(localName = "car")
@NamedQueries({
        @NamedQuery(name = "Car.findAll", query = "select c from Car c order by c.brand, c.model"),
        @NamedQuery(name = "Car.findByPlate", query = "select c from Car c where c.plate = :plate")
})
public class Car implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 17)
    private String vin;

    @Column(nullable = false, length = 50)
    private String brand;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(nullable = false, length = 12)
    private String plate;

    @Column(name = "production_year")
    private Integer year;

    @Column(name = "owner_name", nullable = false, length = 120)
    private String ownerName;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepairOrder> orders = new ArrayList<>();

    public Car() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /**
     * В REST-представлении список нарядов не отдаём: иначе получим рекурсию
     * order → car → orders → ... Навигация выполняется отдельным ресурсом
     * /api/orders?carId=...
     */
    @JsonIgnore
    public List<RepairOrder> getOrders() {
        return orders;
    }

    public void setOrders(List<RepairOrder> orders) {
        this.orders = orders;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + plate + ")";
    }
}
