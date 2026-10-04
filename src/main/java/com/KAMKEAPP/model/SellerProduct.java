/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.annotation.JsonIgnore
 *  javax.persistence.CascadeType
 *  javax.persistence.CollectionTable
 *  javax.persistence.Column
 *  javax.persistence.ElementCollection
 *  javax.persistence.Entity
 *  javax.persistence.GeneratedValue
 *  javax.persistence.GenerationType
 *  javax.persistence.Id
 *  javax.persistence.JoinColumn
 *  javax.persistence.ManyToOne
 *  javax.persistence.OneToMany
 */
package com.KAMKEAPP.model;

import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerAnalyticsEvent;
import com.KAMKEAPP.model.Specification;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

@Entity
public class SellerProduct {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false)
    private String username;
    private String brandName;
    private String productName;
    private String modelNumber;
    private String productUOM;
    private String serviceCategory;
    private String category;
    private String subCategory;
    private String productType;
    @Column(columnDefinition="TEXT")
    private String productDescription;
    @ElementCollection
    @CollectionTable(name="seller_product_use", joinColumns={@JoinColumn(name="seller_product_id")})
    @Column(name="use_case")
    private List<String> productUse = new ArrayList<String>();
    @ElementCollection
    @CollectionTable(name="seller_product_features", joinColumns={@JoinColumn(name="seller_product_id")})
    @Column(name="feature", columnDefinition="TEXT")
    private List<String> features;
    @ElementCollection
    @CollectionTable(name="seller_product_specifications", joinColumns={@JoinColumn(name="seller_product_id")})
    private List<Specification> specifications;
    private String warranty;
    private String madeInCountry;
    @Column(length=1000)
    private String imageUrl;
    private String price;
    private String units;
    private String msq;
    private String sellerType;
    @ManyToOne
    @JoinColumn(name="seller_id")
    @JsonIgnore
    private Seller seller;
    @OneToMany(mappedBy="product", cascade={CascadeType.ALL}, orphanRemoval=true)
    @JsonIgnore
    private List<SellerAnalyticsEvent> analyticsEvents;

    public String getMadeInCountry() {
        return this.madeInCountry;
    }

    public void setMadeInCountry(String madeInCountry) {
        this.madeInCountry = madeInCountry;
    }

    public List<SellerAnalyticsEvent> getAnalyticsEvents() {
        return this.analyticsEvents;
    }

    public void setAnalyticsEvents(List<SellerAnalyticsEvent> analyticsEvents) {
        this.analyticsEvents = analyticsEvents;
    }

    public String getSellerType() {
        return this.sellerType;
    }

    public void setSellerType(String sellerType) {
        this.sellerType = sellerType;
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

    public String getMsq() {
        return this.msq;
    }

    public void setMsq(String msq) {
        this.msq = msq;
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

    public String getProductDescription() {
        return this.productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public List<String> getProductUse() {
        return this.productUse;
    }

    public void setProductUse(List<String> productUse) {
        this.productUse = productUse;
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

    public Seller getSeller() {
        return this.seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }
}

