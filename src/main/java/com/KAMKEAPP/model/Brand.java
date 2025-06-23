package com.KAMKEAPP.model;

import javax.persistence.*;

@Entity
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String brandName;
    private String brandLogo;
    private String brandDescription;
    private String typeOfBrand;

    // Constructors
    public Brand() {
    }

    public Brand(String username  ,String brandName, String brandLogo, String brandDescription, String typeOfBrand) {
        this.username =username;
        this.brandName = brandName;
        this.brandLogo = brandLogo;
        this.brandDescription = brandDescription;
        this.typeOfBrand = typeOfBrand;
    }

    // Getters and Setters
	public void setId(Long id) {
		this.id = id;
	}
    
    public Long getId() {
        return id;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getBrandLogo() {
        return brandLogo;
    }

    public void setBrandLogo(String brandLogo) {
        this.brandLogo = brandLogo;
    }

    public String getBrandDescription() {
        return brandDescription;
    }

    public void setBrandDescription(String brandDescription) {
        this.brandDescription = brandDescription;
    }

    public String getTypeOfBrand() {
        return typeOfBrand;
    }

    public void setTypeOfBrand(String typeOfBrand) {
        this.typeOfBrand = typeOfBrand;
    }

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

    
}
