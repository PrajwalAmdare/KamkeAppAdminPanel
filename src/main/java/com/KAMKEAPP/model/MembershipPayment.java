package com.KAMKEAPP.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.Table;

@Entity
@Table(
    name = "membership_payments",
    indexes = {
        @Index(name = "idx_membership_payments_user", columnList = "user_id"),
        @Index(name = "idx_membership_payments_status", columnList = "status"),
        @Index(name = "idx_membership_payments_payment_id", columnList = "payment_id")
    }
)
public class MembershipPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "plan_id", nullable = true)
    private Long planId;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private MembershipPaymentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private MembershipPaymentSource source;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "order_id", length = 100)
    private String orderId;

    @Column(name = "payment_id", length = 100)
    private String paymentId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public MembershipPayment() {
        this.createdAt = LocalDateTime.now();
    }

    public MembershipPayment(Long userId, Long planId, BigDecimal amount,
                             MembershipPaymentType type, MembershipPaymentSource source,
                             String status, String orderId, String paymentId) {
        this.userId = userId;
        this.planId = planId;
        this.amount = amount;
        this.type = type;
        this.source = source;
        this.status = status;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.createdAt = LocalDateTime.now();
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

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public MembershipPaymentType getType() {
        return type;
    }

    public void setType(MembershipPaymentType type) {
        this.type = type;
    }

    public MembershipPaymentSource getSource() {
        return source;
    }

    public void setSource(MembershipPaymentSource source) {
        this.source = source;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
