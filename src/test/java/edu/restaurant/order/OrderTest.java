package edu.restaurant.order;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InvalidCustomerException;
import edu.restaurant.exception.InvalidItemException;
import edu.restaurant.exception.InvalidOrderStateException;
import edu.restaurant.exception.ItemNotFoundException;
import edu.restaurant.menu.Drink;
import edu.restaurant.menu.Food;
import edu.restaurant.menu.MenuItem;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderTest {
    private Order order;
    private MenuItem burger;
    private MenuItem cola;

    @BeforeEach
    void setUp() {
        order = new Order("O1", new Customer("C1", "Esra"));
        burger = new Food("F1", "Burger", new BigDecimal("120"));
        cola = new Drink("D1", "Cola", new BigDecimal("40"));
    }

    @Test
    void constructor_nullCustomer_throwsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Order("O2", null));
    }

        @Test
    void constructor_newOrder_isOpen() {
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void constructor_newOrder_hasNoLines() {
        assertTrue(order.getLines().isEmpty());
    }

    @Test
    void addItem_validItem_addsOneLine() {
        order.addItem(burger, 2);
        assertEquals(1, order.getLines().size());
    }

    @Test
    void addItem_validItem_storesQuantity() {
        order.addItem(burger, 2);
        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void addItem_sameItemTwice_keepsSingleLine() {
        order.addItem(burger, 1);
        order.addItem(burger, 2);
        assertEquals(1, order.getLines().size());
    }

    @Test
    void addItem_sameItemTwice_sumsQuantities() {
        order.addItem(burger, 1);
        order.addItem(burger, 2);
        assertEquals(3, order.getLines().get(0).getQuantity());
    }

    @Test
    void addItem_zeroQuantity_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class, () -> order.addItem(burger, 0));
    }

    @Test
    void addItem_negativeQuantity_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class, () -> order.addItem(burger, -1));
    }

    @Test
    void addItem_nullItem_throwsInvalidItemException() {
        assertThrows(InvalidItemException.class, () -> order.addItem(null, 1));
    }

    @Test
    void addItem_cancelledOrder_throwsInvalidOrderStateException() {
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> order.addItem(burger, 1));
    }

    @Test
    void addItem_paidOrder_throwsInvalidOrderStateException() {
        order.addItem(burger, 1);
        order.markPaid();
        assertThrows(InvalidOrderStateException.class, () -> order.addItem(cola, 1));
    }

    @Test
    void removeItem_existingItem_removesLine() {
        order.addItem(burger, 1);
        order.removeItem("F1");
        assertTrue(order.getLines().isEmpty());
    }

    @Test
    void removeItem_itemNotInOrder_throwsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class, () -> order.removeItem("F1"));
    }

    @Test
    void removeItem_cancelledOrder_throwsInvalidOrderStateException() {
        order.addItem(burger, 1);
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> order.removeItem("F1"));
    }

    @Test
    void getTotal_emptyOrder_returnsZero() {
        assertEquals(new BigDecimal("0.00"), order.getTotal());
    }

    @Test
    void getTotal_multipleLines_returnsSumOfSubtotals() {
        order.addItem(burger, 2);
        order.addItem(cola, 3);
        assertEquals(new BigDecimal("360.00"), order.getTotal());
    }

    @Test
    void getLines_returnedList_cannotBeModified() {
        order.addItem(burger, 1);
        assertThrows(UnsupportedOperationException.class, () -> order.getLines().clear());
    }

    @Test
    void cancel_openOrder_setsStatusCancelled() {
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancel_alreadyCancelled_throwsInvalidOrderStateException() {
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> order.cancel());
    }

    @Test
    void cancel_paidOrder_throwsInvalidOrderStateException() {
        order.addItem(burger, 1);
        order.markPaid();
        assertThrows(InvalidOrderStateException.class, () -> order.cancel());
    }

    @Test
    void markPaid_orderWithItems_setsStatusPaid() {
        order.addItem(burger, 1);
        order.markPaid();
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void markPaid_emptyOrder_throwsInvalidOrderStateException() {
        assertThrows(InvalidOrderStateException.class, () -> order.markPaid());
    }

    @Test
    void markPaid_cancelledOrder_throwsInvalidOrderStateException() {
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> order.markPaid());
    }

    @Test
    void ensurePayable_openOrderWithItems_doesNotThrow() {
        order.addItem(burger, 1);
        assertDoesNotThrow(() -> order.ensurePayable());
    }

    @Test
    void ensurePayable_emptyOrder_throwsInvalidOrderStateException() {
        assertThrows(InvalidOrderStateException.class, () -> order.ensurePayable());
    }

    @Test
    void ensurePayable_cancelledOrder_throwsInvalidOrderStateException() {
        order.addItem(burger, 1);
        order.cancel();
        assertThrows(InvalidOrderStateException.class, () -> order.ensurePayable());
    }
}