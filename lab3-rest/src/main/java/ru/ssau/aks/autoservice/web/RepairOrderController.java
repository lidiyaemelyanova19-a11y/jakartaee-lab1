package ru.ssau.aks.autoservice.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.ssau.aks.autoservice.entity.RepairOrder;
import ru.ssau.aks.autoservice.service.CarService;
import ru.ssau.aks.autoservice.service.RepairOrderService;

import java.time.LocalDate;

@Controller
@RequestMapping("/orders")
public class RepairOrderController {

    private final RepairOrderService orderService;
    private final CarService carService;

    public RepairOrderController(RepairOrderService orderService, CarService carService) {
        this.orderService = orderService;
        this.carService = carService;
    }

    @GetMapping
    public String list(@RequestParam(name = "edit", required = false) Long edit, Model model) {
        RepairOrder order = edit == null ? newOrder() : orderService.findById(edit);
        model.addAttribute("orders", orderService.findAll());
        model.addAttribute("cars", carService.findAll());
        model.addAttribute("order", order);
        model.addAttribute("carId", order.getCar() != null ? order.getCar().getId() : null);
        model.addAttribute("statuses", new String[]{"NEW", "IN_PROGRESS", "DONE", "CANCELLED"});
        model.addAttribute("editing", edit != null);
        return "orders";
    }

    @PostMapping
    public String save(@ModelAttribute("order") RepairOrder order,
                       @RequestParam(name = "carId", required = false) Long carId) {
        if (carId != null) {
            order.setCar(carService.findById(carId));
        }
        if (order.getOpenedAt() == null) {
            order.setOpenedAt(LocalDate.now());
        }
        orderService.save(order);
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        orderService.delete(id);
        return "redirect:/orders";
    }

    private static RepairOrder newOrder() {
        RepairOrder order = new RepairOrder();
        order.setOpenedAt(LocalDate.now());
        order.setStatus("NEW");
        return order;
    }
}
