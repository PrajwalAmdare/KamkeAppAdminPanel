package com.KAMKEAPP.service;

import java.math.BigDecimal;

public interface PayoutGateway {
    String pay(Long userId, BigDecimal amount);
}
