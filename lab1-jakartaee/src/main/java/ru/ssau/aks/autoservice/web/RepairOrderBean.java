package ru.ssau.aks.autoservice.web;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import ru.ssau.aks.autoservice.entity.Car;
import ru.ssau.aks.autoservice.entity.RepairOrder;
import ru.ssau.aks.autoservice.service.CarService;
import ru.ssau.aks.autoservice.service.RepairOrderService;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * Слой представления: CDI-бин для заказ-нарядов.
 */
@Named("orderBean")
@ViewScoped
public class RepairOrderBean implements Serializable {

    private static final long serialVersionUID = 1L;

    static final List<String> STATUSES = List.of("NEW", "IN_PROGRESS", "DONE", "CANCELLED");

    @EJB
    private RepairOrderService orderService;

    @EJB
    private CarService carService;

    private List<RepairOrder> orders;
    private List<Car> cars;
    private RepairOrder draft = new RepairOrder();
    private Long selectedCarId;

    @PostConstruct
    public void init() {
        refresh();
        cars = carService.findAll();
    }

    public void refresh() {
        orders = orderService.findAll();
        cars = carService.findAll();
    }

    public String save() {
        if (selectedCarId == null) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Выберите автомобиль");
            return null;
        }
        boolean isNew = draft.getId() == null;
        draft.setCar(carService.findById(selectedCarId));
        if (draft.getOpenedAt() == null) {
            draft.setOpenedAt(LocalDate.now());
        }
        orderService.save(draft);
        refresh();
        draft = new RepairOrder();
        selectedCarId = null;
        addMessage(FacesMessage.SEVERITY_INFO,
                isNew ? "Заказ-наряд создан" : "Заказ-наряд обновлён");
        return null;
    }

    public String edit(Long id) {
        draft = orderService.findById(id);
        selectedCarId = draft.getCar() != null ? draft.getCar().getId() : null;
        return null;
    }

    public String delete(Long id) {
        orderService.delete(id);
        refresh();
        draft = new RepairOrder();
        selectedCarId = null;
        addMessage(FacesMessage.SEVERITY_INFO, "Заказ-наряд удалён");
        return null;
    }

    public String cancel() {
        draft = new RepairOrder();
        selectedCarId = null;
        return null;
    }

    private void addMessage(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, text));
    }

    public List<RepairOrder> getOrders() {
        return orders;
    }

    public List<Car> getCars() {
        return cars;
    }

    public List<String> getStatuses() {
        return STATUSES;
    }

    public RepairOrder getDraft() {
        return draft;
    }

    public void setDraft(RepairOrder draft) {
        this.draft = draft;
    }

    public Long getSelectedCarId() {
        return selectedCarId;
    }

    public void setSelectedCarId(Long selectedCarId) {
        this.selectedCarId = selectedCarId;
    }

    public boolean isEditMode() {
        return draft != null && draft.getId() != null;
    }
}
