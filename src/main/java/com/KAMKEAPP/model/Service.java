package com.KAMKEAPP.model;

import javax.persistence.*;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Service {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private String providerFor;
	    private String experiance;
	    
	    private String providerRange;
	    private String visitCharge;

	    private String rateList; // This will store the file name

	    @ElementCollection
	    private List<String> skills;

	    @ElementCollection
	    private List<String> expertise;
	    
	    @ElementCollection
	    private List<String> qualification;
	    
	    @ElementCollection
	    private List<String> spRegMembership;

	    @ManyToOne
	    @JoinColumn(name = "service_provider_id")
	    @JsonIgnore
	    private ServiceProvider serviceProvider;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public ServiceProvider getServiceProvider() {
        return serviceProvider;
    }

    public void setServiceProvider(ServiceProvider serviceProvider) {
        this.serviceProvider = serviceProvider;
    }


    
}
