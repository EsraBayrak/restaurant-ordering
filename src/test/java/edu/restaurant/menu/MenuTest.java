package edu.restaurant.menu;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InvalidItemException;
import edu.restaurant.exception.ItemNotFoundException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuTest {
    private Menu menu;
    private MenuItem burger;
    private MenuItem cola;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        burger = new Food("F1", "Burger", new BigDecimal("120"));
        cola = new Drink("D1", "Cola", new BigDecimal("40"));
    }

    @Test
    void addItem_validItem_appearsInMenu() {
        menu.addItem(burger);
        assertEquals(1, menu.getItems().size());
    }

    @Test
    void addItem_duplicateId_throwsInvalidItemException() {
        menu.addItem(burger);
        assertThrows(InvalidItemException.class,
                () -> menu.addItem(new Food("F1", "Other", new BigDecimal("10"))));
    }

    @Test
    void addItem_null_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class, () -> menu.addItem(null));
    }

    @Test
    void getItem_existingId_returnsItem() {
        menu.addItem(burger);
        assertSame(burger, menu.getItem("F1"));
    }

    @Test
    void getItem_unknownId_throwsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> menu.getItem("X9"));
    }

    @Test
    void getItems_returnsItemsInInsertionOrder() {
        menu.addItem(burger);
        menu.addItem(cola);
        assertEquals(java.util.List.of(burger, cola), menu.getItems());
    }

    @Test
    void getItems_returnedList_cannotBeModified() {
        menu.addItem(burger);
        assertThrows(UnsupportedOperationException.class, () -> menu.getItems().clear());
    }

    @Test
    void getItemsByCategory_returnsOnlyMatchingItems() {
        menu.addItem(burger);
        menu.addItem(cola);
        assertEquals(java.util.List.of(cola), menu.getItemsByCategory(Category.DRINK));
    }

    @Test
    void getItemsByCategory_noMatch_returnsEmptyList() {
        menu.addItem(burger);
        assertTrue(menu.getItemsByCategory(Category.DESSERT).isEmpty());
    }
}