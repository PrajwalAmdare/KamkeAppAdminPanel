package com.KAMKEAPP.model;

import java.util.List;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
@Entity
public class ServiceOrConsultantFor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String serviceOrConsultantFor;

    @ManyToOne
    @JoinColumn(name = "typeOfProfession_id", nullable = false)
    @JsonBackReference
    private TypeOfProfession typeOfProfession;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Skills> skills;

    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Expertise> expertise;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getServiceOrConsultantFor() { return serviceOrConsultantFor; }
    public void setServiceOrConsultantFor(String serviceOrConsultantFor) { this.serviceOrConsultantFor = serviceOrConsultantFor; }

    public TypeOfProfession getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(TypeOfProfession typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public List<Skills> getSkills() { return skills; }
    public void setSkills(List<Skills> skills) { this.skills = skills; }

    public List<Expertise> getExpertise() { return expertise; }
    public void setExpertise(List<Expertise> expertise) { this.expertise = expertise; }
}
