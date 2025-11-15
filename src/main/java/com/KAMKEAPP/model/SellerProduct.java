package com.KAMKEAPP.model;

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

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class SellerProduct {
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
	@CollectionTable(name = "seller_product_use", joinColumns = @JoinColumn(name = "seller_product_id"))
	@Column(name = "use_case")
	private List<String> productUse = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "seller_product_features", joinColumns = { @JoinColumn(name = "seller_product_id") })
	@Column(name = "feature", columnDefinition = "TEXT")
	private List<String> features;

	@ElementCollection
	@CollectionTable(name = "seller_product_specifications", joinColumns = { @JoinColumn(name = "seller_product_id") })
	private List<Specification> specifications;

	private String warranty;

	@Column(length = 1000)
	private String imageUrl;

	private String price;

	private String units;
	
	private String msq;

	private String sellerType;

	@ManyToOne
	@JoinColumn(name = "seller_id")
	@JsonIgnore // Prevent infinite recursion during serialization
	private Seller seller;
	
	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonIgnore
	private List<SellerAnalyticsEvent> analyticsEvents;


	public String getSellerType() {
		return sellerType;
	}

	public void setSellerType(String sellerType) {
		this.sellerType = sellerType;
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

	public String getMsq() {
		return msq;
	}

	public void setMsq(String msq) {
		this.msq = msq;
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

	public Seller getSeller() {
		return seller;
	}

	public void setSeller(Seller seller) {
		this.seller = seller;
	}

}
