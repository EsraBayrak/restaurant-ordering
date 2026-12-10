package edu.restaurant.order;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;

class CustomerTest {

        @Test
    void constructor_validData_storesId() {
        assertEquals("C1", new Customer("C1", "Esra").getId());
    }

    @Test
    void constructor_validData_storesName() {
        assertEquals("Esra", new Customer("C1", "Esra").getName());
    }

    @Test
    void constructor_blankId_throwsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Customer(" ", "Esra"));
    }

    @Test
    void constructor_nullName_throwsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> new Customer("C1", null));
    }
}