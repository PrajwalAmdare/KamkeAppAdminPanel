package com.KAMKEAPP.model;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.*;


@Entity
public class ProductInfoTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username; 

    private String brandName;
    private String productName;
    private String modelNumber;
    private String productUOM;
    private String serviceCategory;
    private String category;
    private String subCategory;
    private String productType;
    
    @Column(columnDefinition = "TEXT")
    private String productDescription;
   
    @ElementCollection
    @CollectionTable(name="product_use", joinColumns=@JoinColumn(name="product_id"))
    @Column(name="use_case")
    private List<String> productUse = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name="product_features", joinColumns=@JoinColumn(name="product_id"))
    @Column(name="feature")
    private List<String> features = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name="product_specifications", joinColumns=@JoinColumn(name="product_id"))
    private List<Specification> specifications = new ArrayList<>();

    private String warranty;
    
    private String madeInCountry;
    
    @Column(length = 1000)
    private String imageUrl;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getBrandName() {
		return brandName;
	}

	public void setBrandName(String brandName) {
		this.brandName = brandName;
	}


	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public String getProductUOM() {
		return productUOM;
	}

	public void setProductUOM(String productUOM) {
		this.productUOM = productUOM;
	}

	public String getServiceCategory() {
		return serviceCategory;
	}

	public void setServiceCategory(String serviceCategory) {
		this.serviceCategory = serviceCategory;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getSubCategory() {
		return subCategory;
	}

	public void setSubCategory(String subCategory) {
		this.subCategory = subCategory;
	}

	public String getProductType() {
		return productType;
	}

	public void setProductType(String productType) {
		this.productType = productType;
	}

	public String getProductDescription() {
		return productDescription;
	}

	public void setProductDescription(String productDescription) {
		this.productDescription = productDescription;
	}

	public List<String> getProductUse() {
		return productUse;
	}

	public void setProductUse(List<String> productUse) {
		this.productUse = productUse;
	}

	public List<String> getFeatures() {
		return features;
	}

	public void setFeatures(List<String> features) {
		this.features = features;
	}

	public List<Specification> getSpecifications() {
		return specifications;
	}

	public void setSpecifications(List<Specification> specifications) {
		this.specifications = specifications;
	}

	public String getWarranty() {
		return warranty;
	}

	public void setWarranty(String warranty) {
		this.warranty = warranty;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getMadeInCountry() {
		return madeInCountry;
	}

	public void setMadeInCountry(String madeInCountry) {
		this.madeInCountry = madeInCountry;
	}

 
}
