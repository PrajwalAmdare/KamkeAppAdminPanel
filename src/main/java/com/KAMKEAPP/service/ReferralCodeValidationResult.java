package com.KAMKEAPP.service;

import java.util.HashMap;

public class ReferralCodeValidationResult extends HashMap<String, Object> {

    public ReferralCodeValidationResult() {
    }

    public ReferralCodeValidationResult(boolean valid, String message, String code,
                                        Long ownerUserId, String ownerDisplayName, boolean adminCode) {
        put("valid", valid);
        put("message", message);
        put("code", code);
        put("ownerUserId", ownerUserId);
        put("ownerDisplayName", ownerDisplayName);
        put("isAdminCode", adminCode);
    }

    public static ReferralCodeValidationResult valid(String code, Long ownerUserId, String ownerDisplayName, boolean adminCode) {
        String msg = adminCode
                ? "Valid Admin referral code."
                : "Valid referral code of " + (ownerDisplayName != null ? ownerDisplayName : code);
        return new ReferralCodeValidationResult(true, msg, code, ownerUserId, ownerDisplayName, adminCode);
    }

    public static ReferralCodeValidationResult invalid(String message, String code) {
        return new ReferralCodeValidationResult(false, message, code, null, null, false);
    }

    public boolean isValid() {
        return Boolean.TRUE.equals(get("valid"));
    }

    public String getMessage() {
        return (String) get("message");
    }

    public String getCode() {
        return (String) get("code");
    }

    public Long getOwnerUserId() {
        return (Long) get("ownerUserId");
    }

    public String getOwnerDisplayName() {
        return (String) get("ownerDisplayName");
    }

    public boolean isAdminCode() {
        return Boolean.TRUE.equals(get("isAdminCode"));
    }
}
