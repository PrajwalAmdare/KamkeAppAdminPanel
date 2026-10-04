/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

public class ReferralDetailDTO {
    private int srNo;
    private String name;
    private String mainService;
    private String mobileNumber;
    private String membershipStatus;
    private Double membershipAmount;
    private Double referralIncome;

    public ReferralDetailDTO() {
    }

    public ReferralDetailDTO(int srNo, String name, String mainService, String mobileNumber, String membershipStatus, Double membershipAmount, Double referralIncome) {
        this.srNo = srNo;
        this.name = name;
        this.mainService = mainService;
        this.mobileNumber = mobileNumber;
        this.membershipStatus = membershipStatus;
        this.membershipAmount = membershipAmount;
        this.referralIncome = referralIncome;
    }

    public int getSrNo() {
        return this.srNo;
    }

    public void setSrNo(int srNo) {
        this.srNo = srNo;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMainService() {
        return this.mainService;
    }

    public void setMainService(String mainService) {
        this.mainService = mainService;
    }

    public String getMobileNumber() {
        return this.mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getMembershipStatus() {
        return this.membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public Double getMembershipAmount() {
        return this.membershipAmount;
    }

    public void setMembershipAmount(Double membershipAmount) {
        this.membershipAmount = membershipAmount;
    }

    public Double getReferralIncome() {
        return this.referralIncome;
    }

    public void setReferralIncome(Double referralIncome) {
        this.referralIncome = referralIncome;
    }
}

