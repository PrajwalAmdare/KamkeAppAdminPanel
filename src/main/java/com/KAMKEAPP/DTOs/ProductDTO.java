/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.DTOs.BrandDTO;
import com.KAMKEAPP.DTOs.SellerDTO;
import com.KAMKEAPP.model.Specification;
import java.util.List;

public class ProductDTO {
    private Long id;
    private String username;
    private String brandName;
    private String productName;
    private String modelNumber;
    private String productUOM;
    private String serviceCategory;
    private String category;
    private String subCategory;
    private String productType;
    private List<String> productUse;
    private String productDescription;
    private List<String> features;
    private List<Specification> specifications;
    private String warranty;
    private String imageUrl;
    private String price;
    private String units;
    private SellerDTO seller;
    private BrandDTO brandDetails;
    private double distance;
    private String msq;
    private String madeInCountry;

    public String getMsq() {
        return this.msq;
    }

    public void setMsq(String msq) {
        this.msq = msq;
    }

    public String getMadeInCountry() {
        return this.madeInCountry;
    }

    public void setMadeInCountry(String madeInCountry) {
        this.madeInCountry = madeInCountry;
    }

    public double getDistance() {
        return this.distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBrandName() {
        return this.brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getProductName() {
        return this.productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getModelNumber() {
        return this.modelNumber;
    }

    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }

    public String getProductUOM() {
        return this.productUOM;
    }

    public void setProductUOM(String productUOM) {
        this.productUOM = productUOM;
    }

    public String getServiceCategory() {
        return this.serviceCategory;
    }

    public void setServiceCategory(String serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubCategory() {
        return this.subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getProductType() {
        return this.productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public List<String> getProductUse() {
        return this.productUse;
    }

    public void setProductUse(List<String> productUse) {
        this.productUse = productUse;
    }

    public String getProductDescription() {
        return this.productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public List<String> getFeatures() {
        return this.features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public List<Specification> getSpecifications() {
        return this.specifications;
    }

    public void setSpecifications(List<Specification> specifications) {
        this.specifications = specifications;
    }

    public String getWarranty() {
        return this.warranty;
    }

    public void setWarranty(String warranty) {
        this.warranty = warranty;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getPrice() {
        return this.price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getUnits() {
        return this.units;
    }

    public void setUnits(String units) {
        this.units = units;
    }

    public SellerDTO getSeller() {
        return this.seller;
    }

    public void setSeller(SellerDTO seller) {
        this.seller = seller;
    }

    public BrandDTO getBrandDetails() {
        return this.brandDetails;
    }

    public void setBrandDetails(BrandDTO brandDetails) {
        this.brandDetails = brandDetails;
    }
}

