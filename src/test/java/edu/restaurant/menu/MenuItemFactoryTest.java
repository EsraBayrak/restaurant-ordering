package edu.restaurant.menu;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InvalidItemException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MenuItemFactoryTest {

        @Test
    void create_foodCategory_returnsFoodItem() {
        MenuItem item = MenuItemFactory.create(Category.FOOD, "F1", "Burger", new BigDecimal("120"));
        assertInstanceOf(Food.class, item);
    }

    @Test
    void create_foodCategory_setsFoodCategory() {
        MenuItem item = MenuItemFactory.create(Category.FOOD, "F1", "Burger", new BigDecimal("120"));
        assertEquals(Category.FOOD, item.getCategory());
    }

    @Test
    void create_drinkCategory_returnsDrinkItem() {
        MenuItem item = MenuItemFactory.create(Category.DRINK, "D1", "Cola", new BigDecimal("40"));
        assertInstanceOf(Drink.class, item);
    }

    @Test
    void create_dessertCategory_returnsDessertItem() {
        MenuItem item = MenuItemFactory.create(Category.DESSERT, "S1", "Baklava", new BigDecimal("90"));
        assertInstanceOf(Dessert.class, item);
    }

    @Test
    void create_price_isRoundedToTwoDecimals() {
        MenuItem item = MenuItemFactory.create(Category.FOOD, "F1", "Burger", new BigDecimal("120"));
        assertEquals(new BigDecimal("120.00"), item.getPrice());
    }

    @Test
    void create_nullCategory_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class,
                () -> MenuItemFactory.create(null, "F1", "Burger", new BigDecimal("120")));
    }

    @Test
    void create_blankName_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class,
                () -> MenuItemFactory.create(Category.FOOD, "F1", " ", new BigDecimal("120")));
    }

    @Test
    void create_blankId_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class,
                () -> MenuItemFactory.create(Category.FOOD, "", "Burger", new BigDecimal("120")));
    }

    @Test
    void create_zeroPrice_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class,
                () -> MenuItemFactory.create(Category.FOOD, "F1", "Burger", BigDecimal.ZERO));
    }

    @Test
    void create_negativePrice_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class,
                () -> MenuItemFactory.create(Category.FOOD, "F1", "Burger", new BigDecimal("-5")));
    }
}