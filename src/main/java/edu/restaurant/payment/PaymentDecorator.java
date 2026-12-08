package edu.restaurant.payment;

import edu.restaurant.exception.PaymentFailedException;
import java.math.BigDecimal;

public abstract class PaymentDecorator implements PaymentMethod {
    private final PaymentMethod wrapped;

    protected PaymentDecorator(PaymentMethod wrapped) {
        if (wrapped == null) {
            throw new PaymentFailedException("Wrapped payment method must not be null");
        }
        this.wrapped = wrapped;
    }

    @Override
    public PaymentResult pay(BigDecimal orderTotal) {
        if (orderTotal == null) {
            throw new PaymentFailedException("Order total must not be null");
        }
        return wrapped.pay(adjust(orderTotal));
    }

    protected abstract BigDecimal adjust(BigDecimal orderTotal);
}