package com.KAMKEAPP.model;

import javax.persistence.*;

import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
public class Expertise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String expertiseName;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    @JsonBackReference
    private ServiceOrConsultantFor service;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExpertiseName() { return expertiseName; }
    public void setExpertiseName(String expertiseName) { this.expertiseName = expertiseName; }

    public ServiceOrConsultantFor getService() { return service; }
    public void setService(ServiceOrConsultantFor service) { this.service = service; }
}
