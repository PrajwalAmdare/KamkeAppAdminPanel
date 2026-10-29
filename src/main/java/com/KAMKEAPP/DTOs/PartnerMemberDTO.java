package com.KAMKEAPP.DTOs;

public class PartnerMemberDTO {
    private Long userId;
    private String name;
    private String mobile;
    private String mainService;
    private String role;
    private String membershipStatus; // "ACTIVE" or "INACTIVE"
    private String membershipPlanName;
    private String membershipExpiry;
    private String referralCode;
    private String referredByCode;
    private String joinedDate;
    private double walletBalance;
    private double totalEarned;

    public PartnerMemberDTO() {
    }

    public PartnerMemberDTO(Long userId, String name, String mobile, String mainService, String role,
                           String membershipStatus, String membershipPlanName, String membershipExpiry,
                           String referralCode, String referredByCode, String joinedDate,
                           double walletBalance, double totalEarned) {
        this.userId = userId;
        this.name = name;
        this.mobile = mobile;
        this.mainService = mainService;
        this.role = role;
        this.membershipStatus = membershipStatus;
        this.membershipPlanName = membershipPlanName;
        this.membershipExpiry = membershipExpiry;
        this.referralCode = referralCode;
        this.referredByCode = referredByCode;
        this.joinedDate = joinedDate;
        this.walletBalance = walletBalance;
        this.totalEarned = totalEarned;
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

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMainService() {
        return mainService;
    }

    public void setMainService(String mainService) {
        this.mainService = mainService;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public String getMembershipPlanName() {
        return membershipPlanName;
    }

    public void setMembershipPlanName(String membershipPlanName) {
        this.membershipPlanName = membershipPlanName;
    }

    public String getMembershipExpiry() {
        return membershipExpiry;
    }

    public void setMembershipExpiry(String membershipExpiry) {
        this.membershipExpiry = membershipExpiry;
    }

    public String getReferralCode() {
        return referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public String getReferredByCode() {
        return referredByCode;
    }

    public void setReferredByCode(String referredByCode) {
        this.referredByCode = referredByCode;
    }

    public String getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(String joinedDate) {
        this.joinedDate = joinedDate;
    }

    public double getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public double getTotalEarned() {
        return totalEarned;
    }

    public void setTotalEarned(double totalEarned) {
        this.totalEarned = totalEarned;
    }
}
