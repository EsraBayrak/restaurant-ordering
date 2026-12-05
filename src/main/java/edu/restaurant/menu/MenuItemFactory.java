package edu.restaurant.menu;

import edu.restaurant.exception.InvalidItemException;
import java.math.BigDecimal;

public final class MenuItemFactory {
    private MenuItemFactory() { }

    public static MenuItem create(Category category, String id, String name, BigDecimal price) {
        if (category == null) {
            throw new InvalidItemException("Category must not be null");
        }
        return switch (category) {
            case FOOD -> new Food(id, name, price);
            case DRINK -> new Drink(id, name, price);
            case DESSERT -> new Dessert(id, name, price);
        };
    }
}