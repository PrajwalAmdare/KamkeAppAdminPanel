/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import java.util.List;

public class TypeOfProfessionDTO {
    private Long id;
    private String typeOfProfession;
    private List<String> serviceNames;

    public TypeOfProfessionDTO(Long id, String typeOfProfession, List<String> serviceNames) {
        this.id = id;
        this.typeOfProfession = typeOfProfession;
        this.serviceNames = serviceNames;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public List<String> getServiceNames() {
        return this.serviceNames;
    }

    public void setServiceNames(List<String> serviceNames) {
        this.serviceNames = serviceNames;
    }
}

