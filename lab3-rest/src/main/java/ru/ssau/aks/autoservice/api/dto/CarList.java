package ru.ssau.aks.autoservice.api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import ru.ssau.aks.autoservice.entity.Car;

import java.util.List;

/**
 * Обёртка коллекции автомобилей для XML: &lt;cars&gt;&lt;car&gt;...&lt;/car&gt;&lt;/cars&gt;.
 */
@JacksonXmlRootElement(localName = "cars")
public class CarList {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "car")
    private List<Car> cars;

    public CarList() {
    }

    public CarList(List<Car> cars) {
        this.cars = cars;
    }

    public List<Car> getCars() {
        return cars;
    }

    public void setCars(List<Car> cars) {
        this.cars = cars;
    }
}
