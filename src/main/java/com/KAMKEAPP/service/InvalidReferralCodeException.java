package com.KAMKEAPP.service;

public class InvalidReferralCodeException extends IllegalArgumentException {
    public InvalidReferralCodeException(String message) {
        super(message);
    }
}
