package com.KAMKEAPP.model;

import javax.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
public class TypeOfProfession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String typeOfProfession;

    @OneToMany(mappedBy = "typeOfProfession", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("profession-services")
    private List<ServiceOrConsultantFor> services;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(String typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public List<ServiceOrConsultantFor> getServices() { return services; }
    public void setServices(List<ServiceOrConsultantFor> services) { this.services = services; }
}
