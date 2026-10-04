/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Expertise;

public class ExpertiseDTO {
    private Long id;
    private String expertiseName;
    private String providerFor;
    private String typeOfProfession;

    public ExpertiseDTO(Expertise expertise) {
        this.id = expertise.getId();
        this.expertiseName = expertise.getExpertiseName();
        this.providerFor = expertise.getProviderFor();
        this.typeOfProfession = expertise.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExpertiseName() {
        return this.expertiseName;
    }

    public void setExpertiseName(String expertiseName) {
        this.expertiseName = expertiseName;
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

