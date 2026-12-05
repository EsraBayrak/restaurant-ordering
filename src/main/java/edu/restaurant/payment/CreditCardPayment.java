package edu.restaurant.payment;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class CreditCardPayment implements PaymentMethod {
    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.02");

    private final String cardNumber;
    private final BigDecimal limit;

    public CreditCardPayment(String cardNumber, BigDecimal limit) {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new PaymentFailedException("Card number must be 16 digits");
        }
        if (limit == null || limit.signum() < 0) {
            throw new PaymentFailedException("Card limit must not be negative");
        }
        this.cardNumber = cardNumber;
        this.limit = limit;
    }

    @Override
    public PaymentResult pay(BigDecimal orderTotal) {
        if (orderTotal == null || orderTotal.signum() <= 0) {
            throw new PaymentFailedException("Order total must be positive");
        }
        BigDecimal charged = orderTotal
                .multiply(BigDecimal.ONE.add(COMMISSION_RATE))
                .setScale(2, RoundingMode.HALF_UP);
        if (charged.compareTo(limit) > 0) {
            throw new InsufficientPaymentException(
                    "Charge " + charged + " exceeds card limit " + limit);
        }
        return new PaymentResult("CREDIT_CARD", charged, BigDecimal.ZERO.setScale(2));
    }

    public String getMaskedCardNumber() {
        return "**** **** **** " + cardNumber.substring(12);
    }
}