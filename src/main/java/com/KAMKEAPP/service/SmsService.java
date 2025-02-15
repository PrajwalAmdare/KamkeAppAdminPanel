package com.KAMKEAPP.service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class SmsService {


    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final int OTP_EXPIRATION = 5; // OTP expiry in minutes

    // Generate OTP and store it in Redis
    public String generateOtp(String mobile) {
        String otp = String.valueOf(new Random().nextInt(9000) + 1000); // 6-digit OTP
        redisTemplate.opsForValue().set(mobile, otp, OTP_EXPIRATION, TimeUnit.MINUTES);
        return otp;
    }

    // Validate OTP
    public boolean validateOtp(String mobile, String otp) {
        String storedOtp = redisTemplate.opsForValue().get(mobile);
        return storedOtp != null && storedOtp.equals(otp);
    }

    // Delete OTP after validation
    public void deleteOtp(String mobile) {
        redisTemplate.delete(mobile);
    }

}
