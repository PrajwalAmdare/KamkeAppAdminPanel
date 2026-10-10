/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
 *  javax.persistence.ElementCollection
 *  javax.persistence.Entity
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.ServiceProvider;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class Service {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String providerFor;
    private String experiance;
    private String providerRange;
    private String visitCharge;
    private String rateList;
    private String serviceImage;
    @Column(columnDefinition="TEXT")
    private String about;
    private String linkedin;
    private String instagram;
    private String facebook;
    private String whatsapp;
    @ElementCollection
    private List<String> skills;
    @ElementCollection
    private List<String> expertise;
    @ElementCollection
    private List<String> qualification;
    @ElementCollection
    private List<String> spRegMembership;
    @ManyToOne
    @JoinColumn(name="service_provider_id")
    @JsonIgnore
    private ServiceProvider serviceProvider;

    public String getServiceImage() {
        return this.serviceImage;
    }

    public void setServiceImage(String serviceImage) {
        this.serviceImage = serviceImage;
    }

    public String getAbout() {
        return this.about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getLinkedin() {
        return this.linkedin;
    }

    public void setLinkedin(String linkedin) {
        this.linkedin = linkedin;
    }

    public String getInstagram() {
        return this.instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getFacebook() {
        return this.facebook;
    }

    public void setFacebook(String facebook) {
        this.facebook = facebook;
    }

    public String getWhatsapp() {
        return this.whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProviderFor() {
        return this.providerFor;
    }

    public void setProviderFor(String providerFor) {
        this.providerFor = providerFor;
    }

    public String getExperiance() {
        return this.experiance;
    }

    public void setExperiance(String experiance) {
        this.experiance = experiance;
    }

    public List<String> getQualification() {
        return this.qualification;
    }

    public void setQualification(List<String> qualification) {
        this.qualification = qualification;
    }

    public List<String> getSpRegMembership() {
        return this.spRegMembership;
    }

    public void setSpRegMembership(List<String> spRegMembership) {
        this.spRegMembership = spRegMembership;
    }

    public String getRateList() {
        return this.rateList;
    }

    public void setRateList(String rateList) {
        this.rateList = rateList;
    }

    public String getProviderRange() {
        return this.providerRange;
    }

    public void setProviderRange(String providerRange) {
        this.providerRange = providerRange;
    }

    public String getVisitCharge() {
        return this.visitCharge;
    }

    public void setVisitCharge(String visitCharge) {
        this.visitCharge = visitCharge;
    }

    public List<String> getSkills() {
        return this.skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<String> getExpertise() {
        return this.expertise;
    }

    public void setExpertise(List<String> expertise) {
        this.expertise = expertise;
    }

    public ServiceProvider getServiceProvider() {
        return this.serviceProvider;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }
}
