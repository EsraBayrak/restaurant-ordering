package edu.restaurant.menu;

import edu.restaurant.exception.InvalidItemException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class MenuItem {
    private final String id;
    private final String name;
    private final BigDecimal price;

    protected MenuItem(String id, String name, BigDecimal price) {
        if (id == null || id.isBlank()) {
            throw new InvalidItemException("Item id must not be empty");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidItemException("Item name must not be empty");
        }
        if (price == null || price.signum() <= 0) {
            throw new InvalidItemException("Item price must be positive");
        }
        this.id = id;
        this.name = name;
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }

    public abstract Category getCategory();
}