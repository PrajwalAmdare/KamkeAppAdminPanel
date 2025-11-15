package com.KAMKEAPP.DTOs;

import java.util.List;

public class ServiceProviderDetailsDTO {

	private long id;
    private long serviceId;
    private String username;
    private String name;
    private String mobileNo;
    private String email;
    private String address;
    private String typeOfProfession;
    private String modeOfService;
    private String teamOf;
    private String rateList;
    private String providerRange;
    private String visitCharge;
    private String gender;
    private String providerName;
    private String availibility;
    private String providerFor;
    private String experiance;
    private List<String> qualification;
    private List<String> spRegMembership;

    private List<String> skills;
    private List<String> expertise;
    private String latitude;
    private String longitude;
    
    private double distance; // in kilometers

    
    

	public long getServiceId() {
		return serviceId;
	}

	public void setServiceId(long serviceId) {
		this.serviceId = serviceId;
	}

	public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
    
    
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
	public String getProviderFor() {
		return providerFor;
	}
	public void setProviderFor(String providerFor) {
		this.providerFor = providerFor;
	}
	public String getExperiance() {
		return experiance;
	}
	public void setExperiance(String experiance) {
		this.experiance = experiance;
	}
	
	public List<String> getQualification() {
		return qualification;
	}

	public void setQualification(List<String> qualification) {
		this.qualification = qualification;
	}

	public List<String> getSpRegMembership() {
		return spRegMembership;
	}

	public void setSpRegMembership(List<String> spRegMembership) {
		this.spRegMembership = spRegMembership;
	}

	public List<String> getSkills() {
		return skills;
	}
	public void setSkills(List<String> skills) {
		this.skills = skills;
	}
	public List<String> getExpertise() {
		return expertise;
	}
	public void setExpertise(List<String> expertise) {
		this.expertise = expertise;
	}
	public String getLatitude() {
		return latitude;
	}
	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}
	public String getLongitude() {
		return longitude;
	}
	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	
	
	
}

