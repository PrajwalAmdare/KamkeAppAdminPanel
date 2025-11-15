package com.KAMKEAPP.DTOs;

import java.util.List;
import java.util.Map;

import com.KAMKEAPP.model.SellerProduct;

public class SellerFullAnalyticsDTO {
	private Map<String, Long> profileViewStats;
    private List<SellerProduct> topProducts;
    private SellerProduct mostSearchedProduct;
    private long searchAppearanceCount;
    private long uniqueCustomerProfileViews;
    
    
	public SellerFullAnalyticsDTO(Map<String, Long> profileViewStats, List<SellerProduct> topProducts,
			SellerProduct mostSearchedProduct, long searchAppearanceCount, long uniqueCustomerProfileViews) {
		super();
		this.profileViewStats = profileViewStats;
		this.topProducts = topProducts;
		this.mostSearchedProduct = mostSearchedProduct;
		this.searchAppearanceCount = searchAppearanceCount;
		this.uniqueCustomerProfileViews = uniqueCustomerProfileViews;
	}
	
	
	public SellerFullAnalyticsDTO() {
		super();
	}


	public Map<String, Long> getProfileViewStats() {
		return profileViewStats;
	}
	public void setProfileViewStats(Map<String, Long> profileViewStats) {
		this.profileViewStats = profileViewStats;
	}
	public List<SellerProduct> getTopProducts() {
		return topProducts;
	}
	public void setTopProducts(List<SellerProduct> topProducts) {
		this.topProducts = topProducts;
	}
	public SellerProduct getMostSearchedProduct() {
		return mostSearchedProduct;
	}
	public void setMostSearchedProduct(SellerProduct mostSearchedProduct) {
		this.mostSearchedProduct = mostSearchedProduct;
	}
	public long getSearchAppearanceCount() {
		return searchAppearanceCount;
	}
	public void setSearchAppearanceCount(long searchAppearanceCount) {
		this.searchAppearanceCount = searchAppearanceCount;
	}
	public long getUniqueCustomerProfileViews() {
		return uniqueCustomerProfileViews;
	}
	public void setUniqueCustomerProfileViews(long uniqueCustomerProfileViews) {
		this.uniqueCustomerProfileViews = uniqueCustomerProfileViews;
	}

   
}

