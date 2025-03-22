package com.KAMKEAPP.model;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
public class Expertise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String expertiseName;

    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", referencedColumnName = "id",nullable = false)
    @JsonIgnoreProperties("skills") 
    private ServiceOrConsultantFor service;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExpertiseName() { return expertiseName; }
    public void setExpertiseName(String expertiseName) { this.expertiseName = expertiseName; }

    public ServiceOrConsultantFor getService() { return service; }
    public void setService(ServiceOrConsultantFor service) { this.service = service; }
}
