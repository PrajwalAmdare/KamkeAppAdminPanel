package com.KAMKEAPP.DTOs;

import java.util.List;

public class ServiceConsultantRequest {
    private Long serviceProviderId;
    private String providerFor;
    private String experiance;
    private String providerRange;
    private String visitCharge;
    private String rateList;
    private String serviceImage;
    private List<String> skills;
    private List<String> expertise;
    private List<String> qualification;
    private List<String> spRegMembership;
    private String about;
    private String linkedin;
    private String instagram;
    private String facebook;
    private String whatsapp;

    public Long getServiceProviderId() {
        return this.serviceProviderId;
    }

    public void setServiceProviderId(Long serviceProviderId) {
        this.serviceProviderId = serviceProviderId;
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

    public String getRateList() {
        return this.rateList;
    }

    public void setRateList(String rateList) {
        this.rateList = rateList;
    }

    public String getServiceImage() {
        return this.serviceImage;
    }

    public void setServiceImage(String serviceImage) {
        this.serviceImage = serviceImage;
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
}
