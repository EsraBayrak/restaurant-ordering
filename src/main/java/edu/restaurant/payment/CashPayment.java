package edu.restaurant.payment;

import edu.restaurant.exception.InsufficientPaymentException;
import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;

public class CashPayment implements PaymentMethod {
    private final BigDecimal tendered;

    public CashPayment(BigDecimal tendered) {
        if (tendered == null || tendered.signum() < 0) {
            throw new PaymentFailedException("Cash amount must not be negative");
        }
        this.tendered = tendered;
    }

    @Override
    public PaymentResult pay(BigDecimal orderTotal) {
        if (orderTotal == null || orderTotal.signum() <= 0) {
            throw new PaymentFailedException("Order total must be positive");
        }
        if (tendered.compareTo(orderTotal) < 0) {
            throw new InsufficientPaymentException(
                    "Cash " + tendered + " is less than total " + orderTotal);
        }
        return new PaymentResult("CASH", orderTotal, tendered.subtract(orderTotal));
    }
}