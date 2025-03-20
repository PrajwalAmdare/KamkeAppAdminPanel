package com.KAMKEAPP.DTOs;

public class SkillsDTO {
    private Long id;
    private String skillName;
    private String serviceName;

    public SkillsDTO(Long id, String skillName, String serviceName) {
        this.id = id;
        this.skillName = skillName;
        this.serviceName = serviceName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
}
