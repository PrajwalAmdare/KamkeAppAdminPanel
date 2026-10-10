package com.KAMKEAPP.service;

public class ReferralCodeRequiredException extends IllegalArgumentException {
    public ReferralCodeRequiredException(String message) {
        super(message);
    }
}
