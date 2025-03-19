package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Role;

public class RegistrationRequest {
	// common
	private long id;
	private String username;
	private String password;
	private String name;
	private String mobileNo;
	private String email;
	private String address;
	private Role role;
	private boolean flag;

	// Customer fields
	// Same As Common

	// Seller fields
	private String shopName;
	private String shopOpenTime;
	private String shopCloseTime;
	private String sellerType;
	
	// Manufacturer fields
	// Same As Common

	// Service Provider field
	private String typeOfProfession;
	private String modeOfService;
	private String teamOf;
	private String providerFor;
	private String skills;
	private String expertise;
	private String experiance;
	private String spRegMembership;
	private String qualification;
	private String rateList;
	private String providerRange;
	private String visitCharge;
	private String gender;
	private String providerName;
	private String availibility;
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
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
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
	public boolean isFlag() {
		return flag;
	}
	public void setFlag(boolean flag) {
		this.flag = flag;
	}
	
	public String getShopName() {
		return shopName;
	}
	public void setShopName(String shopName) {
		this.shopName = shopName;
	}
	public String getShopOpenTime() {
		return shopOpenTime;
	}
	public void setShopOpenTime(String shopOpenTime) {
		this.shopOpenTime = shopOpenTime;
	}
	public String getShopCloseTime() {
		return shopCloseTime;
	}
	public void setShopCloseTime(String shopCloseTime) {
		this.shopCloseTime = shopCloseTime;
	}
	public String getSellerType() {
		return sellerType;
	}
	public void setSellerType(String sellerType) {
		this.sellerType = sellerType;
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
	public String getProviderFor() {
		return providerFor;
	}
	public void setProviderFor(String providerFor) {
		this.providerFor = providerFor;
	}
	public String getSkills() {
		return skills;
	}
	public void setSkills(String skills) {
		this.skills = skills;
	}
	public String getExpertise() {
		return expertise;
	}
	public void setExpertise(String expertise) {
		this.expertise = expertise;
	}
	public String getExperiance() {
		return experiance;
	}
	public void setExperiance(String experiance) {
		this.experiance = experiance;
	}
	public String getSpRegMembership() {
		return spRegMembership;
	}
	public void setSpRegMembership(String spRegMembership) {
		this.spRegMembership = spRegMembership;
	}
	public String getQualification() {
		return qualification;
	}
	public void setQualification(String qualification) {
		this.qualification = qualification;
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
