/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Consultancy;

public class ConsultancyDTO {
    private Long id;
    private String consultancyName;
    private String providerFor;
    private String typeOfProfession;

    public ConsultancyDTO(Consultancy consultancy) {
        this.id = consultancy.getId();
        this.consultancyName = consultancy.getConsultancyName();
        this.providerFor = consultancy.getProviderFor();
        this.typeOfProfession = consultancy.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConsultancyName() {
        return this.consultancyName;
    }

    public void setConsultancyName(String consultancyName) {
        this.consultancyName = consultancyName;
    }

    public String getProviderFor() {
        return this.providerFor;
    }

    public void setProviderFor(String providerFor) {
        this.providerFor = providerFor;
    }

    public String getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }
}

