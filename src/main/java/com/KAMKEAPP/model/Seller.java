package com.KAMKEAPP.model;

import javax.persistence.*;

@Entity
public class Seller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String username;
    
    @Column(nullable = true)
    private String name;

    @Column(nullable = true)
    private String mobileNo;

    @Column(nullable = true)
    private String email;
    
    @Column(nullable = true)
    private String address;
    
    @Column(nullable = true)
    private boolean flag;
    
    //
    
    @Column(nullable = true)
    private String sellerType;

	@Column(nullable = true)
    private String shopOpenTime;

    @Column(nullable = true)
    private String shopCloseTime; 
    
    @Column(nullable = true)
    private String shopName; 

   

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

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSellerType() {
		return sellerType;
	}

	public void setSellerType(String sellerType) {
		this.sellerType = sellerType;
	}

	public String getShopOpenTime() {
		return shopOpenTime;
	}

	public void setShopOpenTime(String shopOpenTime) {
		this.shopOpenTime = shopOpenTime;
	}

	public String getShopCloseTime() {
		return shopCloseTime;
	}

	public void setShopCloseTime(String shopCloseTime) {
		this.shopCloseTime = shopCloseTime;
	}

	public String getShopName() {
		return shopName;
	}

	public void setShopName(String shopName) {
		this.shopName = shopName;
	}

	public boolean isFlag() {
		return flag;
	}

	public void setFlag(boolean flag) {
		this.flag = flag;
	}
    
    
    
}
