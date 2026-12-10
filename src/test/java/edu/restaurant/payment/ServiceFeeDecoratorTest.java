package edu.restaurant.payment;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ServiceFeeDecoratorTest {
    private static final BigDecimal TEN_PERCENT = new BigDecimal("0.10");

    @Test
    void constructor_nullWrapped_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new ServiceFeeDecorator(null, TEN_PERCENT));
    }

    @Test
    void constructor_nullRate_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), null));
    }

    @Test
    void constructor_zeroRate_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), BigDecimal.ZERO));
    }

    @Test
    void constructor_negativeRate_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), new BigDecimal("-0.1")));
    }

       @Test
    void pay_withCash_addsFeeToChargedAmount() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("200")), TEN_PERCENT);
        assertEquals(new BigDecimal("110.00"), method.pay(new BigDecimal("100.00")).amountCharged());
    }

    @Test
    void pay_withCash_returnsChangeAfterFee() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("200")), TEN_PERCENT);
        assertEquals(new BigDecimal("90.00"), method.pay(new BigDecimal("100.00")).change());
    }

    @Test
    void pay_withCash_keepsWrappedMethodName() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("200")), TEN_PERCENT);
        assertEquals("CASH", method.pay(new BigDecimal("100.00")).methodName());
    }

    @Test
    void pay_withCreditCard_appliesCommissionOnTopOfFee() {
        PaymentMethod method = new ServiceFeeDecorator(
                new CreditCardPayment("1234567812345678", new BigDecimal("500")), TEN_PERCENT);
        PaymentResult r = method.pay(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("112.20"), r.amountCharged());
    }

    @Test
    void pay_cashCoversTotalButNotFee_throwsInsufficientPaymentException() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), TEN_PERCENT);
        assertThrows(InsufficientPaymentException.class, () -> method.pay(new BigDecimal("100.00")));
    }

    @Test
    void pay_nullTotal_throwsPaymentFailedException() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), TEN_PERCENT);
        assertThrows(PaymentFailedException.class, () -> method.pay(null));
    }

    @Test
    void pay_zeroTotal_throwsPaymentFailedException() {
        PaymentMethod method = new ServiceFeeDecorator(new CashPayment(new BigDecimal("100")), TEN_PERCENT);
        assertThrows(PaymentFailedException.class, () -> method.pay(BigDecimal.ZERO));
    }
}