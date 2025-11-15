package com.KAMKEAPP.DTOs;

import java.time.LocalDate;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;

public class UserResponse {
    private Long id;
    private String username;
    private String mobileNo;
    private Role role;
    private String token;

    private boolean newUser;
    
    private String membershipType; // FREE_TRIAL, PAID, NONE
    private String membershipStatus; // ACTIVE, EXPIRED, INACTIVE
    private LocalDate membershipEndDate;
    private String message;

    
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
    
    

    public String getMembershipType() {
		return membershipType;
	}



	public void setMembershipType(String membershipType) {
		this.membershipType = membershipType;
	}



	public String getMembershipStatus() {
		return membershipStatus;
	}



	public void setMembershipStatus(String membershipStatus) {
		this.membershipStatus = membershipStatus;
	}



	public LocalDate getMembershipEndDate() {
		return membershipEndDate;
	}



	public void setMembershipEndDate(LocalDate membershipEndDate) {
		this.membershipEndDate = membershipEndDate;
	}



	public String getMessage() {
		return message;
	}



	public void setMessage(String message) {
		this.message = message;
	}



	// Setters for role-specific objects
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
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Customer getCustomer() {
		return customer;
	}

	public ServiceProvider getServiceProvider() {
		return serviceProvider;
	}

	public Seller getSeller() {
		return seller;
	}

	public Manufacturer getManufacturer() {
		return manufacturer;
	}

	public boolean isNewUser() {
		return newUser;
	}

	public void setNewUser(boolean newUser) {
		this.newUser = newUser;
	}



   
}
