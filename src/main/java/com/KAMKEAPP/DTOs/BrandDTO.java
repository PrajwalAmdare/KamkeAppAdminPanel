package com.KAMKEAPP.DTOs;

public class BrandDTO {
    private String brandName;
    private String brandLogo;
    private String brandDescription;
    private String typeOfBrand;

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
}
