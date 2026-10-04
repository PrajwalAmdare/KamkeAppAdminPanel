/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import java.time.LocalDate;

public class UserResponse {
    private Long id;
    private String username;
    private String mobileNo;
    private Role role;
    private String token;
    private boolean newUser;
    private String membershipType;
    private String membershipStatus;
    private LocalDate membershipEndDate;
    private String message;
    private Double walletBalance;
    private String referralCode;
    private Long planId;
    private String planName;
    private String planDescription;
    private Double planPrice;
    private Integer planDurationInDays;
    private Customer customer;
    private ServiceProvider serviceProvider;
    private Seller seller;
    private Manufacturer manufacturer;

    public UserResponse(Long id, String username, String mobileNo, Role role, String token) {
        this.id = id;
        this.username = username;
        this.mobileNo = mobileNo;
        this.role = role;
        this.token = token;
    }

    public Long getPlanId() {
        return this.planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public String getPlanName() {
        return this.planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanDescription() {
        return this.planDescription;
    }

    public void setPlanDescription(String planDescription) {
        this.planDescription = planDescription;
    }

    public Double getPlanPrice() {
        return this.planPrice;
    }

    public void setPlanPrice(Double planPrice) {
        this.planPrice = planPrice;
    }

    public Integer getPlanDurationInDays() {
        return this.planDurationInDays;
    }

    public void setPlanDurationInDays(Integer planDurationInDays) {
        this.planDurationInDays = planDurationInDays;
    }

    public String getMembershipType() {
        return this.membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }

    public String getMembershipStatus() {
        return this.membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    public LocalDate getMembershipEndDate() {
        return this.membershipEndDate;
    }

    public void setMembershipEndDate(LocalDate membershipEndDate) {
        this.membershipEndDate = membershipEndDate;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public void setManufacturer(Manufacturer manufacturer) {
        this.manufacturer = manufacturer;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public Role getRole() {
        return this.role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public ServiceProvider getServiceProvider() {
        return this.serviceProvider;
    }

    public Seller getSeller() {
        return this.seller;
    }

    public Manufacturer getManufacturer() {
        return this.manufacturer;
    }

    public boolean isNewUser() {
        return this.newUser;
    }

    public void setNewUser(boolean newUser) {
        this.newUser = newUser;
    }

    public Double getWalletBalance() {
        return this.walletBalance;
    }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public String getReferralCode() {
        return this.referralCode;
    }

    public void setReferralCode(String referralCode) {
        this.referralCode = referralCode;
    }
}

