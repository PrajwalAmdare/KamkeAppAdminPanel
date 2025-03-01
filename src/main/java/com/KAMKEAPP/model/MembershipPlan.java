package com.KAMKEAPP.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class MembershipPlan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String planFor;
	private String planName;
	private String description;
	private double price;
	private int durationInDays; // Duration of membership

	// Constructors
	public MembershipPlan() {
	}

	public MembershipPlan(String planFor,String planName, String description, double price, int durationInDays) {
		this.planFor = planFor;
		this.planName = planName;
		this.description = description;
		this.price = price;
		this.durationInDays = durationInDays;
	}

	// Getters & Setters
	public Long getId() {
		return id;
	}

	public String getPlanName() {
		return planName;
	}

	public void setPlanName(String planName) {
		this.planName = planName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getDurationInDays() {
		return durationInDays;
	}

	public void setDurationInDays(int durationInDays) {
		this.durationInDays = durationInDays;
	}

	public String getPlanFor() {
		return planFor;
	}

	public void setPlanFor(String planFor) {
		this.planFor = planFor;
	}

	public void setId(Long id) {
		this.id = id;
	}
}
