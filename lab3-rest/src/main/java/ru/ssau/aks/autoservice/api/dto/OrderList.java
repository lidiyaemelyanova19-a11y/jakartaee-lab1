package ru.ssau.aks.autoservice.api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import ru.ssau.aks.autoservice.entity.RepairOrder;

import java.util.List;

/**
 * Обёртка коллекции заказ-нарядов для XML: &lt;orders&gt;&lt;order&gt;...&lt;/order&gt;&lt;/orders&gt;.
 */
@JacksonXmlRootElement(localName = "orders")
public class OrderList {

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "order")
    private List<RepairOrder> orders;

    public OrderList() {
    }

    public OrderList(List<RepairOrder> orders) {
        this.orders = orders;
    }

    public List<RepairOrder> getOrders() {
        return orders;
    }

    public void setOrders(List<RepairOrder> orders) {
        this.orders = orders;
    }
}
