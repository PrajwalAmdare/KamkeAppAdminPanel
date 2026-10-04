/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonBackReference
 *  javax.persistence.Entity
 *  javax.persistence.FetchType
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.TypeOfProfession;
import com.fasterxml.jackson.annotation.JsonBackReference;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

@Entity
public class InstallationWork {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String installationWorkName;
    private String providerFor;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeOfProfession_id", referencedColumnName="id", nullable=false)
    @JsonBackReference(value="profession-skills")
    private TypeOfProfession typeOfProfession;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="service_id", referencedColumnName="id", nullable=false)
    @JsonBackReference(value="service-skills")
    private ServiceOrConsultantFor service;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInstallationWorkName() {
        return this.installationWorkName;
    }

    public void setInstallationWorkName(String installationWorkName) {
        this.installationWorkName = installationWorkName;
    }

    public String getProviderFor() {
        return this.providerFor;
    }

    public void setProviderFor(String providerFor) {
        this.providerFor = providerFor;
    }

    public TypeOfProfession getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(TypeOfProfession typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public ServiceOrConsultantFor getService() {
        return this.service;
    }

    public void setService(ServiceOrConsultantFor service) {
        this.service = service;
    }
}

