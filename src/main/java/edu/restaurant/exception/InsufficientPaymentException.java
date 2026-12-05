package edu.restaurant.exception;

public class InsufficientPaymentException extends RestaurantException {
    public InsufficientPaymentException(String message) {
        super(message);
    }
}