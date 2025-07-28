package com.KAMKEAPP.model;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
public class Consultancy {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String consultancyName;

    private String providerFor; // Saving providerFor

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "typeOfProfession_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("profession-skills")
    private TypeOfProfession typeOfProfession; // Saving TypeOfProfession in Skills

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("service-skills")
    private ServiceOrConsultantFor service; // Linking Skills to Service

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConsultancyName() { return consultancyName; }
    public void setConsultancyName(String consultancyName) { this.consultancyName = consultancyName; }

    public String getProviderFor() { return providerFor; }
    public void setProviderFor(String providerFor) { this.providerFor = providerFor; }

    public TypeOfProfession getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(TypeOfProfession typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public ServiceOrConsultantFor getService() { return service; }
    public void setService(ServiceOrConsultantFor service) { this.service = service; }

}
