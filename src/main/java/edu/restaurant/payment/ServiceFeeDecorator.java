package edu.restaurant.payment;

import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ServiceFeeDecorator extends PaymentDecorator {
    private final BigDecimal rate;

    public ServiceFeeDecorator(PaymentMethod wrapped, BigDecimal rate) {
        super(wrapped);
        if (rate == null || rate.signum() <= 0) {
            throw new PaymentFailedException("Service fee rate must be positive");
        }
        this.rate = rate;
    }

    @Override
    protected BigDecimal adjust(BigDecimal orderTotal) {
        return orderTotal.multiply(BigDecimal.ONE.add(rate))
                .setScale(2, RoundingMode.HALF_UP);
    }
}