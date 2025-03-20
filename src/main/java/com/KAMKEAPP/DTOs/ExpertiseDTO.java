package com.KAMKEAPP.DTOs;

public class ExpertiseDTO {
    private Long id;
    private String expertiseName;
    private String serviceName;

    public ExpertiseDTO(Long id, String expertiseName, String serviceName) {
        this.id = id;
        this.expertiseName = expertiseName;
        this.serviceName = serviceName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExpertiseName() { return expertiseName; }
    public void setExpertiseName(String expertiseName) { this.expertiseName = expertiseName; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}
