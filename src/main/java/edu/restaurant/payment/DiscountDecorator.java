package edu.restaurant.payment;

import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class DiscountDecorator extends PaymentDecorator {
    private final BigDecimal rate;

    public DiscountDecorator(PaymentMethod wrapped, BigDecimal rate) {
        super(wrapped);
        if (rate == null || rate.signum() <= 0 || rate.compareTo(BigDecimal.ONE) >= 0) {
            throw new PaymentFailedException("Discount rate must be between 0 and 1 (exclusive)");
        }
        this.rate = rate;
    }

    @Override
    protected BigDecimal adjust(BigDecimal orderTotal) {
        return orderTotal.multiply(BigDecimal.ONE.subtract(rate))
                .setScale(2, RoundingMode.HALF_UP);
    }
}