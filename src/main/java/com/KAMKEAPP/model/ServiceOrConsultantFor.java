package com.KAMKEAPP.model;

import java.util.List;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
public class ServiceOrConsultantFor {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String serviceOrConsultantFor;
	private String image;
	

    @ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "typeOfProfession_id", referencedColumnName = "id",nullable = false)
    @JsonIgnoreProperties("services") 
	private TypeOfProfession typeOfProfession;
    

	@OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonBackReference 
	private List<Skills> skills;

	@OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonBackReference 
	private List<Expertise> expertise;

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getServiceOrConsultantFor() {
		return serviceOrConsultantFor;
	}

	public void setServiceOrConsultantFor(String serviceOrConsultantFor) {
		this.serviceOrConsultantFor = serviceOrConsultantFor;
	}

	public TypeOfProfession getTypeOfProfession() {
		return typeOfProfession;
	}

	public void setTypeOfProfession(TypeOfProfession typeOfProfession) {
		this.typeOfProfession = typeOfProfession;
	}

	public List<Skills> getSkills() {
		return skills;
	}

	public void setSkills(List<Skills> skills) {
		this.skills = skills;
	}

	public List<Expertise> getExpertise() {
		return expertise;
	}

	public void setExpertise(List<Expertise> expertise) {
		this.expertise = expertise;
	}
}
