package com.KAMKEAPP.DTOs;

public class WithdrawalItemDTO {
    private Long id;
    private Long userId;
    private String memberName;
    private String mobile;
    private double amount;
    private String status;
    private String requestDate;
    private String payoutId;
    private boolean canRetry;

    public WithdrawalItemDTO() {
    }

    public WithdrawalItemDTO(Long id, Long userId, String memberName, String mobile, double amount,
                            String status, String requestDate, String payoutId, boolean canRetry) {
        this.id = id;
        this.userId = userId;
        this.memberName = memberName;
        this.mobile = mobile;
        this.amount = amount;
        this.status = status;
        this.requestDate = requestDate;
        this.payoutId = payoutId;
        this.canRetry = canRetry;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getPayoutId() {
        return payoutId;
    }

    public void setPayoutId(String payoutId) {
        this.payoutId = payoutId;
    }

    public boolean isCanRetry() {
        return canRetry;
    }

    public void setCanRetry(boolean canRetry) {
        this.canRetry = canRetry;
    }
}
