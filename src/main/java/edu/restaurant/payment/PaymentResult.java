package edu.restaurant.payment;

import java.math.BigDecimal;

public record PaymentResult(String methodName, BigDecimal amountCharged, BigDecimal change) { }