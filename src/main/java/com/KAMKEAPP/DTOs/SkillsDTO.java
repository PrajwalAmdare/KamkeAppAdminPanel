package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.Skills;

public class SkillsDTO {
    private Long id;
    private String skillName;
    private String providerFor;  // New Field
    private String typeOfProfession;  // New Field

    public SkillsDTO(Skills skill) {
        this.id = skill.getId();
        this.skillName = skill.getSkillName();
        this.providerFor = skill.getProviderFor();
        this.typeOfProfession = skill.getTypeOfProfession().getTypeOfProfession();
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSkillName() {
		return skillName;
	}

	public void setSkillName(String skillName) {
		this.skillName = skillName;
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


