package com.KAMKEAPP.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {
    ADMIN, CUSTOMER, SERVICE_PROVIDER, SELLER, MANUFACTURER;
    
    @JsonCreator
    public static Role fromString(String value) {
        return Role.valueOf(value.toUpperCase());
    }
}

