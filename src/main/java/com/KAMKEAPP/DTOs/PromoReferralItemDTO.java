package com.KAMKEAPP.DTOs;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PromoReferralItemDTO {
    private Integer srNo;
    private Long userId;
    private String name;
    private String mobileNo;
    private String service;
    private LocalDate joinedDate;
    private String membershipStatus;
    private BigDecimal planAmount;
    private BigDecimal commissionEarned;

    public PromoReferralItemDTO() {
    }

    public PromoReferralItemDTO(Long userId, String name, String mobileNo, String service,
                                LocalDate joinedDate, String membershipStatus,
                                BigDecimal planAmount, BigDecimal commissionEarned) {
        this(null, userId, name, mobileNo, service, joinedDate, membershipStatus, planAmount, commissionEarned);
    }

    public PromoReferralItemDTO(Integer srNo, Long userId, String name, String mobileNo, String service,
                                LocalDate joinedDate, String membershipStatus,
                                BigDecimal planAmount, BigDecimal commissionEarned) {
        this.srNo = srNo;
        this.userId = userId;
        this.name = name;
        this.mobileNo = mobileNo;
        this.service = service;
        this.joinedDate = joinedDate;
        this.membershipStatus = membershipStatus;
        this.planAmount = planAmount;
        this.commissionEarned = commissionEarned;
    }

    public Integer getSrNo() {
        return srNo;
    }

    public void setSrNo(Integer srNo) {
        this.srNo = srNo;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public String getMobile() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public void setMobile(String mobile) {
        this.mobileNo = mobile;
    }

    public String getService() {
        return service;
    }

    public String getMainService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public void setMainService(String mainService) {
        this.service = mainService;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public BigDecimal getPlanAmount() {
        return planAmount;
    }

    public BigDecimal getAmount() {
        return planAmount;
    }

    public void setPlanAmount(BigDecimal planAmount) {
        this.planAmount = planAmount;
    }

    public void setAmount(BigDecimal amount) {
        this.planAmount = amount;
    }

    public BigDecimal getCommissionEarned() {
        return commissionEarned;
    }

    public BigDecimal getReferralIncome() {
        return commissionEarned;
    }

    public void setCommissionEarned(BigDecimal commissionEarned) {
        this.commissionEarned = commissionEarned;
    }

    public void setReferralIncome(BigDecimal referralIncome) {
        this.commissionEarned = referralIncome;
    }
}
