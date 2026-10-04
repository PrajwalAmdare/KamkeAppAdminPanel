/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.InstallationWork;

public class InstallationWorkDTO {
    private Long id;
    private String installationWorkName;
    private String providerFor;
    private String typeOfProfession;

    public InstallationWorkDTO(InstallationWork installationwork) {
        this.id = installationwork.getId();
        this.installationWorkName = installationwork.getInstallationWorkName();
        this.providerFor = installationwork.getProviderFor();
        this.typeOfProfession = installationwork.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInstallationWorkName() {
        return this.installationWorkName;
    }

    public void setInstallationWorkName(String installationWorkName) {
        this.installationWorkName = installationWorkName;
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

