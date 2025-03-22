package com.KAMKEAPP.model;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
public class TypeOfProfession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String typeOfProfession;

    @OneToMany(mappedBy = "typeOfProfession", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference 
    private List<ServiceOrConsultantFor> services;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(String typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public List<ServiceOrConsultantFor> getServices() { return services; }
    public void setServices(List<ServiceOrConsultantFor> services) { this.services = services; }
}
