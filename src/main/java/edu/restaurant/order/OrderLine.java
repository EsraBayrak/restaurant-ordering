package edu.restaurant.order;

import edu.restaurant.menu.MenuItem;
import java.math.BigDecimal;

public class OrderLine {
    private final MenuItem item;
    private final int quantity;

    OrderLine(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }
    public int getQuantity() { return quantity; }

    public BigDecimal getSubtotal() {
        return item.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    OrderLine withQuantity(int newQuantity) {
        return new OrderLine(item, newQuantity);
    }
}