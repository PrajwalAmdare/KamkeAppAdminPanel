package com.KAMKEAPP.service;

public class PayoutException extends RuntimeException {
    public PayoutException(String message) {
        super(message);
    }

    public PayoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
