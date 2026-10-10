package com.KAMKEAPP.model;

public class MembershipInitiation {
    private final String paymentType;
    private final String paymentId;
    private final Long membershipId;
    private final long amountPaise;
    private final int months;

    public MembershipInitiation(String paymentType, String paymentId, Long membershipId, long amountPaise, int months) {
        this.paymentType = paymentType;
        this.paymentId = paymentId;
        this.membershipId = membershipId;
        this.amountPaise = amountPaise;
        this.months = months;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public Long getMembershipId() {
        return membershipId;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public int getMonths() {
        return months;
    }
}
