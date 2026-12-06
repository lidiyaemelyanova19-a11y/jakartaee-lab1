package ru.ssau.aks.autoservice.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.service.CarService;

@Controller
@RequestMapping("/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public String list(@RequestParam(name = "edit", required = false) Long edit, Model model) {
        model.addAttribute("cars", carService.findAll());
        model.addAttribute("car", edit == null ? new Car() : carService.findById(edit));
        model.addAttribute("editing", edit != null);
        return "cars";
    }

    @PostMapping
    public String save(@ModelAttribute Car car) {
        carService.save(car);
        return "redirect:/cars";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        carService.delete(id);
        return "redirect:/cars";
    }
}
