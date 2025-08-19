package com.KAMKEAPP.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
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
    private String gender;
    
    @Column(nullable = true)
    private String providerName;
    
    @Column(nullable = true)
    private String availibility;
    
    @Column(nullable = true)
    private String latitude;
    
    @Column(nullable = true)
    private String longitude;
    
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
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
