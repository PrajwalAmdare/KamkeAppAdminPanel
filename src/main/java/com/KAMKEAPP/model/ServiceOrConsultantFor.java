package com.KAMKEAPP.model;

import javax.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
public class ServiceOrConsultantFor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String providerFor; // This stays

    private String image;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "typeOfProfession_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("profession-services") // Fixed reference
    private TypeOfProfession typeOfProfession;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("service-skills")
    private List<Skills> skills;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("service-expertise")
    private List<Expertise> expertise;
    
    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("service-spRegistration")
    private List<SpecificRegistrationMaster> spRegistration;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProviderFor() { return providerFor; }
    public void setProviderFor(String providerFor) { this.providerFor = providerFor; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public TypeOfProfession getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(TypeOfProfession typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public List<Skills> getSkills() { return skills; }
    public void setSkills(List<Skills> skills) { this.skills = skills; }

    public List<Expertise> getExpertise() { return expertise; }
    public void setExpertise(List<Expertise> expertise) { this.expertise = expertise; }
    
	public List<SpecificRegistrationMaster> getSpRegistration() { return spRegistration; }
	public void setSpRegistration(List<SpecificRegistrationMaster> spRegistration) { this.spRegistration = spRegistration; }
    
    
}
