package com.KAMKEAPP.DTOs;

public class PartnerOverviewStatsDTO {
    private long totalRegistered;
    private long activeMembers;
    private long inactiveMembers;
    private double totalReferralIncomePaid;
    private long pendingWithdrawals;
    private double pendingWithdrawalAmount;

    public PartnerOverviewStatsDTO() {
    }

    public PartnerOverviewStatsDTO(long totalRegistered, long activeMembers, long inactiveMembers,
                                  double totalReferralIncomePaid, long pendingWithdrawals,
                                  double pendingWithdrawalAmount) {
        this.totalRegistered = totalRegistered;
        this.activeMembers = activeMembers;
        this.inactiveMembers = inactiveMembers;
        this.totalReferralIncomePaid = totalReferralIncomePaid;
        this.pendingWithdrawals = pendingWithdrawals;
        this.pendingWithdrawalAmount = pendingWithdrawalAmount;
    }

    public long getTotalRegistered() {
        return totalRegistered;
    }

    public void setTotalRegistered(long totalRegistered) {
        this.totalRegistered = totalRegistered;
    }

    public long getActiveMembers() {
        return activeMembers;
    }

    public void setActiveMembers(long activeMembers) {
        this.activeMembers = activeMembers;
    }

    public long getInactiveMembers() {
        return inactiveMembers;
    }

    public void setInactiveMembers(long inactiveMembers) {
        this.inactiveMembers = inactiveMembers;
    }

    public double getTotalReferralIncomePaid() {
        return totalReferralIncomePaid;
    }

    public void setTotalReferralIncomePaid(double totalReferralIncomePaid) {
        this.totalReferralIncomePaid = totalReferralIncomePaid;
    }

    public long getPendingWithdrawals() {
        return pendingWithdrawals;
    }

    public void setPendingWithdrawals(long pendingWithdrawals) {
        this.pendingWithdrawals = pendingWithdrawals;
    }

    public double getPendingWithdrawalAmount() {
        return pendingWithdrawalAmount;
    }

    public void setPendingWithdrawalAmount(double pendingWithdrawalAmount) {
        this.pendingWithdrawalAmount = pendingWithdrawalAmount;
    }
}
