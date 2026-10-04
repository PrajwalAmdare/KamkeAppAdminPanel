/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.ReferralHistory;
import java.util.List;

public class ReferralStatsDTO {
    private String referralCode;
    private Double walletBalance;
    private Double totalIncome;
    private Double withdrawableIncome;
    private Boolean withdrawalWindowOpen;
    private Boolean isMembershipActive;
    private List<ReferralHistory> referralHistory;

    public ReferralStatsDTO(String referralCode, Double walletBalance, Double totalIncome, Double withdrawableIncome, Boolean withdrawalWindowOpen, Boolean isMembershipActive, List<ReferralHistory> referralHistory) {
        this.referralCode = referralCode;
        this.walletBalance = walletBalance;
        this.totalIncome = totalIncome;
        this.withdrawableIncome = withdrawableIncome;
        this.withdrawalWindowOpen = withdrawalWindowOpen;
        this.isMembershipActive = isMembershipActive;
        this.referralHistory = referralHistory;
    }

    public String getReferralCode() {
        return this.referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }

    public Double getWalletBalance() {
        return this.walletBalance;
    }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public Double getTotalIncome() {
        return this.totalIncome;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getWithdrawableIncome() {
        return this.withdrawableIncome;
    }

    public void setWithdrawableIncome(Double withdrawableIncome) {
        this.withdrawableIncome = withdrawableIncome;
    }

    public Boolean getWithdrawalWindowOpen() {
        return this.withdrawalWindowOpen;
    }

    public void setWithdrawalWindowOpen(Boolean withdrawalWindowOpen) {
        this.withdrawalWindowOpen = withdrawalWindowOpen;
    }

    public Boolean getIsMembershipActive() {
        return this.isMembershipActive;
    }

    public void setIsMembershipActive(Boolean isMembershipActive) {
        this.isMembershipActive = isMembershipActive;
    }

    public List<ReferralHistory> getReferralHistory() {
        return this.referralHistory;
    }

    public void setReferralHistory(List<ReferralHistory> referralHistory) {
        this.referralHistory = referralHistory;
    }
}

