/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.RepairingWork;

public class RepairingWorkDTO {
    private Long id;
    private String repairingWorkName;
    private String providerFor;
    private String typeOfProfession;

    public RepairingWorkDTO(RepairingWork repairingwork) {
        this.id = repairingwork.getId();
        this.repairingWorkName = repairingwork.getRepairingWorkName();
        this.providerFor = repairingwork.getProviderFor();
        this.typeOfProfession = repairingwork.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRepairingWorkName() {
        return this.repairingWorkName;
    }

    public void setRepairingWorkName(String repairingWorkName) {
        this.repairingWorkName = repairingWorkName;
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

