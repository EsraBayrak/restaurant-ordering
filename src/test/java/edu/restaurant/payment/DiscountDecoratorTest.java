package edu.restaurant.payment;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DiscountDecoratorTest {

    @Test
    void constructor_nullWrapped_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new DiscountDecorator(null, new BigDecimal("0.2")));
    }

    @Test
    void constructor_nullRate_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new DiscountDecorator(new CashPayment(new BigDecimal("100")), null));
    }

    @Test
    void constructor_zeroRate_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new DiscountDecorator(new CashPayment(new BigDecimal("100")), BigDecimal.ZERO));
    }

    @Test
    void constructor_rateOfOne_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new DiscountDecorator(new CashPayment(new BigDecimal("100")), BigDecimal.ONE));
    }

    @Test
    void pay_withCash_reducesChargedAmount() {
        PaymentMethod method = new DiscountDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("0.20"));
        assertEquals(new BigDecimal("80.00"), method.pay(new BigDecimal("100.00")).amountCharged());
    }

    @Test
    void pay_withCash_returnsChangeAfterDiscount() {
        PaymentMethod method = new DiscountDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("0.20"));
        assertEquals(new BigDecimal("20.00"), method.pay(new BigDecimal("100.00")).change());
    }

    @Test
    void pay_discountMakesCashSufficient_succeeds() {
        PaymentMethod method = new DiscountDecorator(new CashPayment(new BigDecimal("90")), new BigDecimal("0.20"));
        assertDoesNotThrow(() -> method.pay(new BigDecimal("100.00")));
    }

    @Test
    void pay_cashStillTooLowAfterDiscount_throwsInsufficientPaymentException() {
        PaymentMethod method = new DiscountDecorator(new CashPayment(new BigDecimal("50")), new BigDecimal("0.20"));
        assertThrows(InsufficientPaymentException.class, () -> method.pay(new BigDecimal("100.00")));
    }

    @Test
    void pay_nullTotal_throwsPaymentFailedException() {
        PaymentMethod method = new DiscountDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("0.20"));
        assertThrows(PaymentFailedException.class, () -> method.pay(null));
    }

   @Test
    void pay_stackedWithServiceFee_chargesCombinedAmount() {
        PaymentMethod method = new ServiceFeeDecorator(
                new DiscountDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("0.10")),
                new BigDecimal("0.10"));
        assertEquals(new BigDecimal("99.00"), method.pay(new BigDecimal("100.00")).amountCharged());
    }

    @Test
    void pay_stackedWithServiceFee_returnsChangeAfterBoth() {
        PaymentMethod method = new ServiceFeeDecorator(
                new DiscountDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("0.10")),
                new BigDecimal("0.10"));
        assertEquals(new BigDecimal("1.00"), method.pay(new BigDecimal("100.00")).change());
    }
}