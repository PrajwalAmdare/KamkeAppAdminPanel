package com.KAMKEAPP.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "referral_earnings")
public class ReferralEarning {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long referrerUserId;

    @Column(nullable = false)
    private String referrerCode;

    @Column(nullable = false)
    private Long referredUserId;

    @Column(name = "membership_id", nullable = false, unique = true)
    private Long membershipId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal membershipAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal incomeAmount;

    @Column(nullable = false)
    private String status = "PAID";

    @Column(nullable = false)
    private LocalDateTime earnedAt = LocalDateTime.now();

    @Column(nullable = false)
    private String description;

    public ReferralEarning() {
    }

    public ReferralEarning(Long referrerUserId, String referrerCode, Long referredUserId, Long membershipId, BigDecimal membershipAmount, BigDecimal incomeAmount, String description) {
        this.referrerUserId = referrerUserId;
        this.referrerCode = referrerCode;
        this.referredUserId = referredUserId;
        this.membershipId = membershipId;
        this.membershipAmount = membershipAmount;
        this.incomeAmount = incomeAmount;
        this.description = description;
        this.earnedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReferrerUserId() {
        return referrerUserId;
    }

    public void setReferrerUserId(Long referrerUserId) {
        this.referrerUserId = referrerUserId;
    }

    public String getReferrerCode() {
        return referrerCode;
    }

    public void setReferrerCode(String referrerCode) {
        this.referrerCode = referrerCode;
    }

    public Long getReferredUserId() {
        return referredUserId;
    }

    public void setReferredUserId(Long referredUserId) {
        this.referredUserId = referredUserId;
    }

    public Long getMembershipId() {
        return membershipId;
    }

    public void setMembershipId(Long membershipId) {
        this.membershipId = membershipId;
    }

    public BigDecimal getMembershipAmount() {
        return membershipAmount;
    }

    public void setMembershipAmount(BigDecimal membershipAmount) {
        this.membershipAmount = membershipAmount;
    }

    public BigDecimal getIncomeAmount() {
        return incomeAmount;
    }

    public void setIncomeAmount(BigDecimal incomeAmount) {
        this.incomeAmount = incomeAmount;
    }

    public BigDecimal getEarningAmount() {
        return incomeAmount;
    }

    public void setEarningAmount(BigDecimal earningAmount) {
        this.incomeAmount = earningAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getEarnedAt() {
        return earnedAt;
    }

    public void setEarnedAt(LocalDateTime earnedAt) {
        this.earnedAt = earnedAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
