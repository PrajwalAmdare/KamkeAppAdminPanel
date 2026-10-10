package com.KAMKEAPP.service;

public interface RazorpayGateway {
    String createOrder(Long userId, long amountPaise);
    String createSubscription(Long userId, long monthlyAmountPaise, int totalCycles);
}
