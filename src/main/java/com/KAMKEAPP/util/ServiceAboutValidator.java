package com.KAMKEAPP.util;

public final class ServiceAboutValidator {
    private ServiceAboutValidator() {
    }

    public static boolean isWithinWordLimit(String about) {
        return about == null || about.trim().isEmpty() || about.trim().split("\\s+").length <= 200;
    }
}
