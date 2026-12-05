package edu.restaurant.exception;

public class InvalidItemException extends RestaurantException {
    public InvalidItemException(String message) {
        super(message);
    }
}