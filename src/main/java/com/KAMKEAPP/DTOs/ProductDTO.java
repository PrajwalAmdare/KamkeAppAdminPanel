package com.KAMKEAPP.DTOs;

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
	private List<com.KAMKEAPP.model.Specification> specifications;
	private String warranty;
	private String imageUrl;
	private String price;
	private String units;
	private SellerDTO seller; // Seller info in each product
	private BrandDTO brandDetails;
	private double distance;
	
	
	
	public double getDistance() {
		return distance;
	}

	public void setDistance(double distance) {
		this.distance = distance;
	}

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
	
	public List<String> getProductUse() {
		return productUse;
	}

	public void setProductUse(List<String> productUse) {
		this.productUse = productUse;
	}

	public String getProductDescription() {
		return productDescription;
	}

	public void setProductDescription(String productDescription) {
		this.productDescription = productDescription;
	}

	public List<String> getFeatures() {
		return features;
	}

	public void setFeatures(List<String> features) {
		this.features = features;
	}

	public List<com.KAMKEAPP.model.Specification> getSpecifications() {
		return specifications;
	}

	public void setSpecifications(List<com.KAMKEAPP.model.Specification> specifications) {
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

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getUnits() {
		return units;
	}

	public void setUnits(String units) {
		this.units = units;
	}

	public SellerDTO getSeller() {
		return seller;
	}

	public void setSeller(SellerDTO seller) {
		this.seller = seller;
	}

	public BrandDTO getBrandDetails() {
		return brandDetails;
	}

	public void setBrandDetails(BrandDTO brandDetails) {
		this.brandDetails = brandDetails;
	}

	// Getters and setters

}
