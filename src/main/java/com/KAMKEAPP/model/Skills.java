package com.KAMKEAPP.model;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
public class Skills {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String skillName;
    private String providerFor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "typeOfProfession_id", referencedColumnName = "id", nullable = false)
    private TypeOfProfession typeOfProfession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("service-skills")
    private ServiceOrConsultantFor service;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getProviderFor() { return providerFor; }
    public void setProviderFor(String providerFor) { this.providerFor = providerFor; }

    public TypeOfProfession getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(TypeOfProfession typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public ServiceOrConsultantFor getService() { return service; }
    public void setService(ServiceOrConsultantFor service) { this.service = service; }
    
}
