package com.KAMKEAPP.model;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
public class Expertise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String expertiseName;

    private String providerFor; // Saving providerFor

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "typeOfProfession_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("profession-expertise")
    private TypeOfProfession typeOfProfession; // Saving TypeOfProfession in Expertise

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", referencedColumnName = "id", nullable = false)
    @JsonBackReference("service-expertise")
    private ServiceOrConsultantFor service; // Linking Expertise to Service

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExpertiseName() { return expertiseName; }
    public void setExpertiseName(String expertiseName) { this.expertiseName = expertiseName; }

    public String getProviderFor() { return providerFor; }
    public void setProviderFor(String providerFor) { this.providerFor = providerFor; }

    public TypeOfProfession getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(TypeOfProfession typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public ServiceOrConsultantFor getService() { return service; }
    public void setService(ServiceOrConsultantFor service) { this.service = service; }
}
