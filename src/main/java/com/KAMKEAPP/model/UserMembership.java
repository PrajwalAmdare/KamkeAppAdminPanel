package com.KAMKEAPP.model;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
public class UserMembership {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long userId;
	private String planFor;
	
	@Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private Role role; 
	
	private String orderId;
	private String paymentId;
	private String status;
	private double amountPaid;

	private LocalDate startDate;
	private LocalDate endDate;
	private boolean freeTrial;

	@ManyToOne
	@JoinColumn(name = "plan_id", nullable = false)
	private MembershipPlan plan;

	public UserMembership() {
	}

	// Getters & Setters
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

	public String getPlanFor() {
		return planFor;
	}

	public void setPlanFor(String role) {
		this.planFor = role;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public double getAmountPaid() {
		return amountPaid;
	}

	public void setAmountPaid(double amountPaid) {
		this.amountPaid = amountPaid;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public boolean isFreeTrial() {
		return freeTrial;
	}

	public void setFreeTrial(boolean freeTrial) {
		this.freeTrial = freeTrial;
	}

	public MembershipPlan getPlan() {
		return plan;
	}

	public void setPlan(MembershipPlan plan) {
		this.plan = plan;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	

}
