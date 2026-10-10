package com.KAMKEAPP.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OtpServiceTest {
    private final OtpService otpService = new OtpService();

    @Test
    void standardOtpHasFourDigits() {
        assertThat(otpService.generateOtp(4)).matches("^[0-9]{4}$");
    }

    @Test
    void forgotPasswordOtpHasSixDigits() {
        assertThat(otpService.generateOtp(6)).matches("^[0-9]{6}$");
    }
}
