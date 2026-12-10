package edu.restaurant.service;

import edu.restaurant.payment.ServiceFeeDecorator;
import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.InvalidCustomerException;
import edu.restaurant.exception.InvalidOrderStateException;
import edu.restaurant.exception.ItemNotFoundException;
import edu.restaurant.exception.OrderNotFoundException;
import edu.restaurant.exception.PaymentFailedException;
import edu.restaurant.menu.Drink;
import edu.restaurant.menu.Food;
import edu.restaurant.menu.Menu;
import edu.restaurant.order.Customer;
import edu.restaurant.order.Order;
import edu.restaurant.order.OrderStatus;
import edu.restaurant.payment.CashPayment;
import edu.restaurant.payment.CreditCardPayment;
import edu.restaurant.payment.PaymentResult;


import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestaurantServiceTest {
    private RestaurantService service;
    private Customer customer;

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F1", "Burger", new BigDecimal("120")));
        menu.addItem(new Drink("D1", "Cola", new BigDecimal("40")));
        service = new RestaurantService(menu);
        customer = new Customer("C1", "Esra");
    }

    @Test
    void getMenu_returnsAllMenuItems() {
        assertEquals(2, service.getMenu().size());
    }

    @Test
    void createOrder_validCustomer_returnsOpenOrder() {
        assertEquals(OrderStatus.OPEN, service.createOrder(customer).getStatus());
    }

    @Test
    void createOrder_validCustomer_keepsCustomer() {
        assertSame(customer, service.createOrder(customer).getCustomer());
    }

    @Test
    void createOrder_twice_generatesDifferentIds() {
        Order first = service.createOrder(customer);
        Order second = service.createOrder(customer);
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void createOrder_nullCustomer_throwsInvalidCustomerException() {
        assertThrows(InvalidCustomerException.class, () -> service.createOrder(null));
    }

    @Test
    void getOrder_existingId_returnsOrder() {
        Order order = service.createOrder(customer);
        assertSame(order, service.getOrder(order.getId()));
    }

    @Test
    void getOrder_unknownId_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.getOrder("O999"));
    }

    @Test
    void addItemToOrder_validItem_addsToOrder() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 2);
        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void addItemToOrder_unknownMenuItem_throwsItemNotFoundException() {
        Order order = service.createOrder(customer);
        assertThrows(ItemNotFoundException.class,
                () -> service.addItemToOrder(order.getId(), "X9", 1));
    }

    @Test
    void addItemToOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> service.addItemToOrder("O999", "F1", 1));
    }

    @Test
    void removeItemFromOrder_existingItem_removesIt() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.removeItemFromOrder(order.getId(), "F1");
        assertTrue(order.getLines().isEmpty());
    }

    @Test
    void removeItemFromOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> service.removeItemFromOrder("O999", "F1"));
    }

    @Test
    void getOrderTotal_orderWithItems_returnsTotal() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.addItemToOrder(order.getId(), "D1", 2);
        assertEquals(new BigDecimal("200.00"), service.getOrderTotal(order.getId()));
    }

    @Test
    void getOrderTotal_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.getOrderTotal("O999"));
    }

    @Test
    void payOrder_cash_returnsChange() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        PaymentResult r = service.payOrder(order.getId(), new CashPayment(new BigDecimal("150")));
        assertEquals(new BigDecimal("30.00"), r.change());
    }

    @Test
    void payOrder_cash_marksOrderPaid() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("150")));
        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void payOrder_creditCard_chargesCommission() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        PaymentResult r = service.payOrder(order.getId(),
                new CreditCardPayment("1234567812345678", new BigDecimal("500")));
        assertEquals(new BigDecimal("122.40"), r.amountCharged());
    }

    @Test
    void payOrder_insufficientCash_throwsInsufficientPaymentException() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        assertThrows(InsufficientPaymentException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("10"))));
    }

    @Test
    void payOrder_insufficientCash_orderStaysOpen() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        try {
            service.payOrder(order.getId(), new CashPayment(new BigDecimal("10")));
        } catch (InsufficientPaymentException expected) {
            // expected: the failed payment must not change the order
        }
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void payOrder_emptyOrder_throwsInvalidOrderStateException() {
        Order order = service.createOrder(customer);
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("10"))));
    }

    @Test
    void payOrder_cancelledOrder_throwsInvalidOrderStateException() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.cancelOrder(order.getId());
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("500"))));
    }

    @Test
    void payOrder_alreadyPaid_throwsInvalidOrderStateException() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("200")));
        assertThrows(InvalidOrderStateException.class,
                () -> service.payOrder(order.getId(), new CashPayment(new BigDecimal("200"))));
    }

    @Test
    void payOrder_nullPaymentMethod_throwsPaymentFailedException() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        assertThrows(PaymentFailedException.class, () -> service.payOrder(order.getId(), null));
    }

    @Test
    void payOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> service.payOrder("O999", new CashPayment(new BigDecimal("10"))));
    }

    @Test
    void cancelOrder_openOrder_setsStatusCancelled() {
        Order order = service.createOrder(customer);
        service.cancelOrder(order.getId());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancelOrder_paidOrder_throwsInvalidOrderStateException() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        service.payOrder(order.getId(), new CashPayment(new BigDecimal("200")));
        assertThrows(InvalidOrderStateException.class, () -> service.cancelOrder(order.getId()));
    }

    @Test
    void cancelOrder_unknownOrder_throwsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.cancelOrder("O999"));
    }

       @Test
    void payOrder_withServiceFeeDecorator_chargesTotalPlusFee() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        PaymentResult r = service.payOrder(order.getId(),
                new ServiceFeeDecorator(new CashPayment(new BigDecimal("150")), new BigDecimal("0.10")));
        assertEquals(new BigDecimal("132.00"), r.amountCharged());
    }

    @Test
    void payOrder_withServiceFeeDecorator_returnsChangeAfterFee() {
        Order order = service.createOrder(customer);
        service.addItemToOrder(order.getId(), "F1", 1);
        PaymentResult r = service.payOrder(order.getId(),
                new ServiceFeeDecorator(new CashPayment(new BigDecimal("150")), new BigDecimal("0.10")));
        assertEquals(new BigDecimal("18.00"), r.change());
    }
}