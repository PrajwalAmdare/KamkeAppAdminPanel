/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.WorkIsFor;

public class WorkIsForDTO {
    private Long id;
    private String workIsForName;
    private String providerFor;
    private String typeOfProfession;

    public WorkIsForDTO(WorkIsFor workisfor) {
        this.id = workisfor.getId();
        this.workIsForName = workisfor.getWorkIsForName();
        this.providerFor = workisfor.getProviderFor();
        this.typeOfProfession = workisfor.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWorkIsForName() {
        return this.workIsForName;
    }

    public void setWorkIsForName(String workIsForName) {
        this.workIsForName = workIsForName;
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

