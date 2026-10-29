package com.KAMKEAPP.DTOs;

public class PartnerSettingsDTO {
    private double commissionPercentage;
    private int withdrawalStartDay;
    private int withdrawalEndDay;
    private double minWithdrawalAmount;
    private String adminReferralCode;

    public PartnerSettingsDTO() {
    }

    public PartnerSettingsDTO(double commissionPercentage, int withdrawalStartDay, int withdrawalEndDay,
                             double minWithdrawalAmount, String adminReferralCode) {
        this.commissionPercentage = commissionPercentage;
        this.withdrawalStartDay = withdrawalStartDay;
        this.withdrawalEndDay = withdrawalEndDay;
        this.minWithdrawalAmount = minWithdrawalAmount;
        this.adminReferralCode = adminReferralCode;
    }

    public double getCommissionPercentage() {
        return commissionPercentage;
    }

    public void setCommissionPercentage(double commissionPercentage) {
        this.commissionPercentage = commissionPercentage;
    }

    public int getWithdrawalStartDay() {
        return withdrawalStartDay;
    }

    public void setWithdrawalStartDay(int withdrawalStartDay) {
        this.withdrawalStartDay = withdrawalStartDay;
    }

    public int getWithdrawalEndDay() {
        return withdrawalEndDay;
    }

    public void setWithdrawalEndDay(int withdrawalEndDay) {
        this.withdrawalEndDay = withdrawalEndDay;
    }

    public double getMinWithdrawalAmount() {
        return minWithdrawalAmount;
    }

    public void setMinWithdrawalAmount(double minWithdrawalAmount) {
        this.minWithdrawalAmount = minWithdrawalAmount;
    }

    public String getAdminReferralCode() {
        return adminReferralCode;
    }

    public void setAdminReferralCode(String adminReferralCode) {
        this.adminReferralCode = adminReferralCode;
    }
}
