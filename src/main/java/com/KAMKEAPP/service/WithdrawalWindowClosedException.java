package com.KAMKEAPP.service;

public class WithdrawalWindowClosedException extends RuntimeException {
    public WithdrawalWindowClosedException() {
        super("Withdrawals are outside the allowed monthly window.");
    }

    public WithdrawalWindowClosedException(String message) {
        super(message);
    }
}
