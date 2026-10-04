/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonManagedReference
 *  javax.persistence.CascadeType
 *  javax.persistence.Entity
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.OneToMany
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class TypeOfProfession {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String typeOfProfession;
    @OneToMany(mappedBy="typeOfProfession", cascade={CascadeType.ALL}, orphanRemoval=true)
    @JsonManagedReference(value="profession-services")
    private List<ServiceOrConsultantFor> services;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(String typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public List<ServiceOrConsultantFor> getServices() {
        return this.services;
    }

    public void setServices(List<ServiceOrConsultantFor> services) {
        this.services = services;
    }
}

