package edu.restaurant.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.restaurant.menu.Food;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderLineTest {

    @Test
    void getSubtotal_multipliesPriceByQuantity() {
        OrderLine line = new OrderLine(new Food("F1", "Burger", new BigDecimal("120")), 3);
        assertEquals(new BigDecimal("360.00"), line.getSubtotal());
    }
}