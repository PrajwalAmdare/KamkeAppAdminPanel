/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.MemberShip;

public class MembershipDTO {
    private Long id;
    private String memberShipName;
    private String providerFor;
    private String typeOfProfession;

    public MembershipDTO(MemberShip membership) {
        this.id = membership.getId();
        this.memberShipName = membership.getMemberShipName();
        this.providerFor = membership.getProviderFor();
        this.typeOfProfession = membership.getTypeOfProfession().getTypeOfProfession();
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMemberShipName() {
        return this.memberShipName;
    }

    public void setMemberShipName(String memberShipName) {
        this.memberShipName = memberShipName;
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

