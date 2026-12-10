package edu.restaurant.payment;

import static org.junit.jupiter.api.Assertions.*;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CreditCardPaymentTest {
    private static final String VALID_CARD = "1234567812345678";

    @Test
    void constructor_nullCardNumber_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(null, new BigDecimal("500")));
    }

    @Test
    void constructor_shortCardNumber_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment("12345", new BigDecimal("500")));
    }

    @Test
    void constructor_nonDigitCardNumber_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment("1234abcd12345678", new BigDecimal("500")));
    }

    @Test
    void constructor_negativeLimit_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(VALID_CARD, new BigDecimal("-1")));
    }

    @Test
    void constructor_nullLimit_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(VALID_CARD, null));
    }

    @Test
    void pay_validPayment_addsTwoPercentCommission() {
        PaymentResult r = new CreditCardPayment(VALID_CARD, new BigDecimal("500"))
                .pay(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("102.00"), r.amountCharged());
    }

        @Test
    void pay_validPayment_returnsZeroChange() {
        PaymentResult r = new CreditCardPayment(VALID_CARD, new BigDecimal("500"))
                .pay(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("0.00"), r.change());
    }

    @Test
    void pay_validPayment_returnsCreditCardMethodName() {
        PaymentResult r = new CreditCardPayment(VALID_CARD, new BigDecimal("500"))
                .pay(new BigDecimal("100.00"));
        assertEquals("CREDIT_CARD", r.methodName());
    }
    @Test
    void pay_commissionWithFraction_isRoundedToTwoDecimals() {
        PaymentResult r = new CreditCardPayment(VALID_CARD, new BigDecimal("500"))
                .pay(new BigDecimal("33.33"));
        assertEquals(new BigDecimal("34.00"), r.amountCharged());
    }

    @Test
    void pay_chargeEqualsLimit_succeeds() {
        PaymentResult r = new CreditCardPayment(VALID_CARD, new BigDecimal("102.00"))
                .pay(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("102.00"), r.amountCharged());
    }

    @Test
    void pay_chargeExceedsLimit_throwsInsufficientPaymentException() {
        assertThrows(InsufficientPaymentException.class,
                () -> new CreditCardPayment(VALID_CARD, new BigDecimal("100"))
                        .pay(new BigDecimal("100.00")));
    }

    @Test
    void pay_zeroTotal_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(VALID_CARD, new BigDecimal("500"))
                        .pay(BigDecimal.ZERO));
    }

    @Test
    void pay_nullTotal_throwsPaymentFailedException() {
        assertThrows(PaymentFailedException.class,
                () -> new CreditCardPayment(VALID_CARD, new BigDecimal("500")).pay(null));
    }
}