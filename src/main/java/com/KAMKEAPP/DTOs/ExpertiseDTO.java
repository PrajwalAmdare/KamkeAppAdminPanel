package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Expertise;

public class ExpertiseDTO {
    private Long id;
    private String expertiseName;
    private String providerFor;  // New Field
    private String typeOfProfession;  // New Field

    public ExpertiseDTO(Expertise expertise) {
        this.id = expertise.getId();
        this.expertiseName = expertise.getExpertiseName();
        this.providerFor = expertise.getProviderFor();
        this.typeOfProfession = expertise.getTypeOfProfession().getTypeOfProfession(); // Extract the name
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getExpertiseName() {
		return expertiseName;
	}

	public void setExpertiseName(String expertiseName) {
		this.expertiseName = expertiseName;
	}

	public String getProviderFor() {
		return providerFor;
	}

	public void setProviderFor(String providerFor) {
		this.providerFor = providerFor;
	}

	public String getTypeOfProfession() {
		return typeOfProfession;
	}

	public void setTypeOfProfession(String typeOfProfession) {
		this.typeOfProfession = typeOfProfession;
	}

    // Getters and Setters
    
    
}
