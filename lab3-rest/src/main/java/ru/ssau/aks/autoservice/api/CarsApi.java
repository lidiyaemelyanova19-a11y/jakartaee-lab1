package ru.ssau.aks.autoservice.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import ru.ssau.aks.autoservice.api.dto.CarList;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.service.CarService;

/**
 * REST-ресурс "Автомобили".
 * Формат ответа и запроса выбирается заголовком Accept / Content-Type
 * либо параметром ?format=json|xml.
 */
@RestController
@RequestMapping("/api/cars")
public class CarsApi {

    private static final String MEDIA = MediaType.APPLICATION_JSON_VALUE + "," + MediaType.APPLICATION_XML_VALUE;

    private final CarService carService;

    public CarsApi(CarService carService) {
        this.carService = carService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public CarList list() {
        return new CarList(carService.findAll());
    }

    @GetMapping(value = "/{id}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Car get(@PathVariable Long id) {
        return carService.findById(id);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public Car create(@RequestBody Car car) {
        car.setId(null);
        return carService.save(car);
    }

    @PutMapping(value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public Car update(@PathVariable Long id, @RequestBody Car car) {
        Car existing = carService.findById(id);
        existing.setVin(car.getVin());
        existing.setBrand(car.getBrand());
        existing.setModel(car.getModel());
        existing.setPlate(car.getPlate());
        existing.setYear(car.getYear());
        existing.setOwnerName(car.getOwnerName());
        return carService.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        carService.findById(id);
        carService.delete(id);
    }

    /** Служебная константа для документации — список поддерживаемых форматов. */
    public static String supportedFormats() {
        return MEDIA;
    }
}
