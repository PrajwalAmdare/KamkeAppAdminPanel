/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonBackReference
 *  com.fasterxml.jackson.annotation.JsonManagedReference
 *  javax.persistence.CascadeType
 *  javax.persistence.Entity
 *  javax.persistence.FetchType
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 *  javax.persistence.OneToMany
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.MemberShip;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.TypeOfProfession;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

@Entity
public class ServiceOrConsultantFor {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String providerFor;
    private String image;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="typeOfProfession_id", referencedColumnName="id", nullable=false)
    @JsonBackReference(value="profession-services")
    private TypeOfProfession typeOfProfession;
    @OneToMany(mappedBy="service", cascade={CascadeType.ALL}, orphanRemoval=true)
    @JsonManagedReference(value="service-skills")
    private List<Skills> skills;
    @OneToMany(mappedBy="service", cascade={CascadeType.ALL}, orphanRemoval=true)
    @JsonManagedReference(value="service-expertise")
    private List<Expertise> expertise;
    @OneToMany(mappedBy="service", cascade={CascadeType.ALL}, orphanRemoval=true)
    @JsonManagedReference(value="service-spRegistration")
    private List<MemberShip> spRegistration;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProviderFor() {
        return this.providerFor;
    }

    public void setProviderFor(String providerFor) {
        this.providerFor = providerFor;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public TypeOfProfession getTypeOfProfession() {
        return this.typeOfProfession;
    }

    public void setTypeOfProfession(TypeOfProfession typeOfProfession) {
        this.typeOfProfession = typeOfProfession;
    }

    public List<Skills> getSkills() {
        return this.skills;
    }

    public void setSkills(List<Skills> skills) {
        this.skills = skills;
    }

    public List<Expertise> getExpertise() {
        return this.expertise;
    }

    public void setExpertise(List<Expertise> expertise) {
        this.expertise = expertise;
    }

    public List<MemberShip> getSpRegistration() {
        return this.spRegistration;
    }

    public void setSpRegistration(List<MemberShip> spRegistration) {
        this.spRegistration = spRegistration;
    }
}

