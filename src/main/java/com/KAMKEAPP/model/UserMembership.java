/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Column
 *  javax.persistence.Entity
 *  javax.persistence.EnumType
 *  javax.persistence.Enumerated
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class UserMembership {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long roleEntityId;
    private String planFor;
    private String mobileNo;
    @Enumerated(value=EnumType.STRING)
    @Column(nullable=true)
    private Role role;
    private String orderId;
    private String subscriptionId;
    private Integer billingMonths;
    private String paymentId;
    private String status;
    private double amountPaid;
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = true)
    private MembershipPaymentType paymentType;
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_source", nullable = true)
    private MembershipPaymentSource paymentSource;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean freeTrial;
    @ManyToOne
    @JoinColumn(name="plan_id", nullable=false)
    private MembershipPlan plan;

    public Long getRoleEntityId() {
        return this.roleEntityId;
    }

    public void setRoleEntityId(Long roleEntityId) {
        this.roleEntityId = roleEntityId;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return this.userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getPlanFor() {
        return this.planFor;
    }

    public void setPlanFor(String role) {
        this.planFor = role;
    }

    public String getOrderId() {
        return this.orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public Integer getBillingMonths() {
        return billingMonths;
    }

    public void setBillingMonths(Integer billingMonths) {
        this.billingMonths = billingMonths;
    }

    public String getPaymentId() {
        return this.paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getAmountPaid() {
        return this.amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return this.endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isFreeTrial() {
        return this.freeTrial;
    }

    public void setFreeTrial(boolean freeTrial) {
        this.freeTrial = freeTrial;
    }

    public MembershipPlan getPlan() {
        return this.plan;
    }

    public void setPlan(MembershipPlan plan) {
        this.plan = plan;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public MembershipPaymentType getPaymentType() {
        return this.paymentType;
    }

    public void setPaymentType(MembershipPaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public MembershipPaymentSource getPaymentSource() {
        return this.paymentSource;
    }

    public void setPaymentSource(MembershipPaymentSource paymentSource) {
        this.paymentSource = paymentSource;
    }
}

