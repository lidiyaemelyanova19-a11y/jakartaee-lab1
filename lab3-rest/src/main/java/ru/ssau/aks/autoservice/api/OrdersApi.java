package ru.ssau.aks.autoservice.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import ru.ssau.aks.autoservice.api.dto.OrderList;
import ru.ssau.aks.autoservice.entity.RepairOrder;
import ru.ssau.aks.autoservice.service.CarService;
import ru.ssau.aks.autoservice.service.RepairOrderService;

import java.util.List;

/**
 * REST-ресурс "Заказ-наряды".
 * Навигация от автомобиля к его нарядам: GET /api/orders?carId=1.
 */
@RestController
@RequestMapping("/api/orders")
public class OrdersApi {

    private final RepairOrderService orderService;
    private final CarService carService;

    public OrdersApi(RepairOrderService orderService, CarService carService) {
        this.orderService = orderService;
        this.carService = carService;
    }

    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public OrderList list(@RequestParam(required = false) Long carId) {
        List<RepairOrder> orders = carId == null
                ? orderService.findAll()
                : orderService.findByCar(carId);
        return new OrderList(orders);
    }

    @GetMapping(value = "/{id}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public RepairOrder get(@PathVariable Long id) {
        return orderService.findById(id);
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public RepairOrder create(@RequestBody RepairOrder order) {
        order.setId(null);
        if (order.getCar() != null && order.getCar().getId() != null) {
            order.setCar(carService.findById(order.getCar().getId()));
        }
        return orderService.save(order);
    }

    @PutMapping(value = "/{id}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public RepairOrder update(@PathVariable Long id, @RequestBody RepairOrder order) {
        RepairOrder existing = orderService.findById(id);
        if (order.getCar() != null && order.getCar().getId() != null) {
            existing.setCar(carService.findById(order.getCar().getId()));
        }
        existing.setDescription(order.getDescription());
        existing.setStatus(order.getStatus());
        existing.setOpenedAt(order.getOpenedAt());
        existing.setClosedAt(order.getClosedAt());
        existing.setCost(order.getCost());
        return orderService.save(existing);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        orderService.findById(id);
        orderService.delete(id);
    }
}
