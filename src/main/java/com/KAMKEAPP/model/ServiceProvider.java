/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Column
 *  javax.persistence.Entity
 *  javax.persistence.EntityListeners
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  org.springframework.data.annotation.CreatedDate
 *  org.springframework.data.jpa.domain.support.AuditingEntityListener
 */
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
@EntityListeners(value={AuditingEntityListener.class})
public class ServiceProvider {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=true)
    private String username;
    @Column(nullable=true)
    private String name;
    @Column(nullable=true)
    private String mobileNo;
    @Column(nullable=true)
    private String email;
    @Column(nullable=true)
    private String address;
    @Column(nullable=true)
    private boolean flag = true;
    @Column(nullable=true)
    private String typeOfProfession;
    @Column(nullable=true)
    private String modeOfService;
    @Column(nullable=true)
    private String teamOf;
    @Column(nullable=true)
    private String gender;
    @Column(nullable=true)
    private String providerName;
    @Column(nullable=true)
    private String availibility;
    @Column(nullable=true)
    private String latitude;
    @Column(nullable=true)
    private String longitude;
    @Column(nullable=true)
    private String facebook;
    @Column(nullable=true)
    private String instagram;
    @Column(nullable=true)
    private String linkedin;
    @Column(nullable=true)
    private String whatsapp;
    @Column(nullable=true, length=1000)
    private String about;
    @CreatedDate
    @Column(nullable=false, updatable=false)
    private LocalDateTime createdAt;

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return this.mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isFlag() {
        return this.flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    public String getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public String getModeOfService() {
        return this.modeOfService;
    }

    public void setModeOfService(String modeOfService) {
        this.modeOfService = modeOfService;
    }

    public String getTeamOf() {
        return this.teamOf;
    }

    public void setTeamOf(String teamOf) {
        this.teamOf = teamOf;
    }

    public String getGender() {
        return this.gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getProviderName() {
        return this.providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getAvailibility() {
        return this.availibility;
    }

    public void setAvailibility(String availibility) {
        this.availibility = availibility;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getFacebook() {
        return this.facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getInstagram() {
        return this.instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getLinkedin() {
        return this.linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getWhatsapp() {
        return this.whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getAbout() {
        return this.about;
    }

    public void setAbout(String about) {
        this.about = about;
    }
}

