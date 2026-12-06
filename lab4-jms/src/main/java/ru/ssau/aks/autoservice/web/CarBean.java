package ru.ssau.aks.autoservice.web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.service.CarService;

import java.io.Serializable;
import java.util.List;

/**
 * Слой представления: CDI-бин, вызывающий сессионный EJB.
 */
@Named("carBean")
@ViewScoped
public class CarBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private CarService carService;

    private List<Car> cars;
    private Car draft = new Car();

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        cars = carService.findAll();
    }

    public String save() {
        boolean isNew = draft.getId() == null;
        carService.save(draft);
        refresh();
        draft = new Car();
        addMessage(FacesMessage.SEVERITY_INFO,
                isNew ? "Автомобиль добавлен" : "Автомобиль обновлён");
        return null;
    }

    public String edit(Long id) {
        draft = carService.findById(id);
        return null;
    }

    public String delete(Long id) {
        carService.delete(id);
        refresh();
        draft = new Car();
        addMessage(FacesMessage.SEVERITY_INFO, "Автомобиль удалён");
        return null;
    }

    public String cancel() {
        draft = new Car();
        return null;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, text));
    }

    public List<Car> getCars() {
        return cars;
    }

    public Car getDraft() {
        return draft;
    }

    public void setDraft(Car draft) {
        this.draft = draft;
    }

    public boolean isEditMode() {
        return draft != null && draft.getId() != null;
    }
}
