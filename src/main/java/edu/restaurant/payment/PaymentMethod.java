package edu.restaurant.payment;

import java.math.BigDecimal;

public interface PaymentMethod {
    PaymentResult pay(BigDecimal orderTotal);
}