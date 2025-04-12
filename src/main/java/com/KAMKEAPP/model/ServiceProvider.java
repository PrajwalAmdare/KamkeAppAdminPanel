package com.KAMKEAPP.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class ServiceProvider {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = true)
    private String username;
    
    @Column(nullable = true)
    private String name;
    
    @Column(nullable = true)
    private String mobileNo;
    
    @Column(nullable = true)
    private String email;
    
    @Column(nullable = true)
    private String address;
       
    @Column(nullable = true)
    private boolean flag;
    
    
    //
    
    
    @Column(nullable = true)
    private String typeOfProfession;
    
    @Column(nullable = true)
    private String modeOfService;
    
    @Column(nullable = true)
    private String teamOf;  
    
    @Column(nullable = true)
    private String rateList;
    
    @Column(nullable = true)
    private String providerRange;
    
    @Column(nullable = true)
    private String visitCharge;
    
    @Column(nullable = true)
    private String gender;
    
    @Column(nullable = true)
    private String providerName;
    
    @Column(nullable = true)
    private String availibility;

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public boolean isFlag() {
		return flag;
	}

	public void setFlag(boolean flag) {
		this.flag = flag;
	}

	public String getTypeOfProfession() {
		return typeOfProfession;
	}

	public void setTypeOfProfession(String typeOfProfession) {
		this.typeOfProfession = typeOfProfession;
	}

	public String getModeOfService() {
		return modeOfService;
	}

	public void setModeOfService(String modeOfService) {
		this.modeOfService = modeOfService;
	}

	public String getTeamOf() {
		return teamOf;
	}

	public void setTeamOf(String teamOf) {
		this.teamOf = teamOf;
	}

	public String getRateList() {
		return rateList;
	}

	public void setRateList(String rateList) {
		this.rateList = rateList;
	}

	public String getProviderRange() {
		return providerRange;
	}

	public void setProviderRange(String providerRange) {
		this.providerRange = providerRange;
	}

	public String getVisitCharge() {
		return visitCharge;
	}

	public void setVisitCharge(String visitCharge) {
		this.visitCharge = visitCharge;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getProviderName() {
		return providerName;
	}

	public void setProviderName(String providerName) {
		this.providerName = providerName;
	}

	public String getAvailibility() {
		return availibility;
	}

	public void setAvailibility(String availibility) {
		this.availibility = availibility;
	}

  
}
