package com.KAMKEAPP.DTOs;

import java.util.List;

public class TypeOfProfessionDTO {
    private Long id;
    private String typeOfProfession;
    private List<String> serviceNames;

    public TypeOfProfessionDTO(Long id, String typeOfProfession, List<String> serviceNames) {
        this.id = id;
        this.typeOfProfession = typeOfProfession;
        this.serviceNames = serviceNames;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeOfProfession() { return typeOfProfession; }
    public void setTypeOfProfession(String typeOfProfession) { this.typeOfProfession = typeOfProfession; }

    public List<String> getServiceNames() { return serviceNames; }
    public void setServiceNames(List<String> serviceNames) { this.serviceNames = serviceNames; }
}
