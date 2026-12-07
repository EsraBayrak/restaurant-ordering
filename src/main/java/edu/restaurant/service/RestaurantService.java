package edu.restaurant.service;

import edu.restaurant.exception.OrderNotFoundException;
import edu.restaurant.exception.PaymentFailedException;
import edu.restaurant.menu.Menu;
import edu.restaurant.menu.MenuItem;
import edu.restaurant.order.Customer;
import edu.restaurant.order.Order;
import edu.restaurant.payment.PaymentMethod;
import edu.restaurant.payment.PaymentResult;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RestaurantService {
    private final Menu menu;
    private final Map<String, Order> orders = new HashMap<>();
    private int nextOrderNumber = 1;

    public RestaurantService(Menu menu) {
        this.menu = menu;
    }

    public List<MenuItem> getMenu() {
        return menu.getItems();
    }

    public Order createOrder(Customer customer) {
        Order order = new Order("O" + nextOrderNumber, customer);
        nextOrderNumber++;
        orders.put(order.getId(), order);
        return order;
    }

    public Order getOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("No order with id: " + orderId);
        }
        return order;
    }

    public void addItemToOrder(String orderId, String itemId, int quantity) {
        Order order = getOrder(orderId);
        MenuItem item = menu.getItem(itemId);
        order.addItem(item, quantity);
    }

    public void removeItemFromOrder(String orderId, String itemId) {
        getOrder(orderId).removeItem(itemId);
    }

    public BigDecimal getOrderTotal(String orderId) {
        return getOrder(orderId).getTotal();
    }

    public PaymentResult payOrder(String orderId, PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            throw new PaymentFailedException("Payment method must not be null");
        }
        Order order = getOrder(orderId);
        order.ensurePayable();
        PaymentResult result = paymentMethod.pay(order.getTotal());
        order.markPaid();
        return result;
    }

    public void cancelOrder(String orderId) {
        getOrder(orderId).cancel();
    }
}