package edu.restaurant.order;

import edu.restaurant.exception.InvalidCustomerException;
import edu.restaurant.exception.InvalidItemException;
import edu.restaurant.exception.InvalidOrderStateException;
import edu.restaurant.exception.ItemNotFoundException;
import edu.restaurant.menu.MenuItem;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private final String id;
    private final Customer customer;
    private final Map<String, OrderLine> lines = new LinkedHashMap<>();
    private OrderStatus status = OrderStatus.OPEN;

    public Order(String id, Customer customer) {
        if (customer == null) {
            throw new InvalidCustomerException("Order must have a customer");
        }
        this.id = id;
        this.customer = customer;
    }

    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public OrderStatus getStatus() { return status; }

    public void addItem(MenuItem item, int quantity) {
        requireOpen();
        if (item == null) {
            throw new InvalidItemException("Item must not be null");
        }
        if (quantity <= 0) {
            throw new InvalidItemException("Quantity must be positive");
        }
        OrderLine existing = lines.get(item.getId());
        int newQuantity = (existing == null) ? quantity : existing.getQuantity() + quantity;
        lines.put(item.getId(), new OrderLine(item, newQuantity));
    }

    public void removeItem(String itemId) {
        requireOpen();
        if (lines.remove(itemId) == null) {
            throw new ItemNotFoundException("Item not in order: " + itemId);
        }
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines.values());
    }

    public BigDecimal getTotal() {
        return lines.values().stream()
                .map(OrderLine::getSubtotal)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public void cancel() {
        requireOpen();
        status = OrderStatus.CANCELLED;
    }

    public void ensurePayable() {
        requireOpen();
        if (lines.isEmpty()) {
            throw new InvalidOrderStateException("Cannot pay an empty order");
        }
    }

    public void markPaid() {
        ensurePayable();
        status = OrderStatus.PAID;
    }

    private void requireOpen() {
        if (status != OrderStatus.OPEN) {
            throw new InvalidOrderStateException("Order is " + status + ", operation not allowed");
        }
    }
}