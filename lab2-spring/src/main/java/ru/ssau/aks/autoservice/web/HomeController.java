package ru.ssau.aks.autoservice.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.ssau.aks.autoservice.service.CarService;
import ru.ssau.aks.autoservice.service.RepairOrderService;

@Controller
public class HomeController {

    private final CarService carService;
    private final RepairOrderService orderService;

    public HomeController(CarService carService, RepairOrderService orderService) {
        this.carService = carService;
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("carsCount", carService.count());
        model.addAttribute("ordersCount", orderService.count());
        return "index";
    }
}
