package edu.restaurant.payment;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CashPaymentTest {

    @Test
    void constructor_negativeAmount_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class, () -> new CashPayment(new BigDecimal("-1")));
    }

    @Test
    void constructor_nullAmount_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class, () -> new CashPayment(null));
    }

        @Test
    void pay_exactAmount_returnsZeroChange() {
        PaymentResult r = new CashPayment(new BigDecimal("100.00")).pay(new BigDecimal("100.00"));
        assertEquals(0, r.change().compareTo(BigDecimal.ZERO));
    }

    @Test
    void pay_validPayment_returnsCashMethodName() {
        PaymentResult r = new CashPayment(new BigDecimal("100.00")).pay(new BigDecimal("100.00"));
        assertEquals("CASH", r.methodName());
    }

    @Test
    void pay_moreThanTotal_returnsChange() {
        PaymentResult r = new CashPayment(new BigDecimal("200.00")).pay(new BigDecimal("160.00"));
        assertEquals(new BigDecimal("40.00"), r.change());
    }

    @Test
    void pay_moreThanTotal_chargesOrderTotal() {
        PaymentResult r = new CashPayment(new BigDecimal("200.00")).pay(new BigDecimal("160.00"));
        assertEquals(new BigDecimal("160.00"), r.amountCharged());
    }

    @Test
    void pay_lessThanTotal_throwsInsufficientPaymentException() {
        assertThrows(InsufficientPaymentException.class,
                () -> new CashPayment(new BigDecimal("50")).pay(new BigDecimal("160.00")));
    }

    @Test
    void pay_zeroTotal_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CashPayment(new BigDecimal("50")).pay(BigDecimal.ZERO));
    }
        @Test
    void pay_nullTotal_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CashPayment(new BigDecimal("50")).pay(null));
    }

       
}