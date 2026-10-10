package com.KAMKEAPP.service;

public class MembershipInactiveException extends RuntimeException {
    public MembershipInactiveException() {
        super("An active membership is required.");
    }

    public MembershipInactiveException(String message) {
        super(message);
    }
}
