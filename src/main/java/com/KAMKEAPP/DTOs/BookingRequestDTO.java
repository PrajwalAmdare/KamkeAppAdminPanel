package com.KAMKEAPP.DTOs;

import java.util.Date;

public class BookingRequestDTO {

    private Long customerId;
    private Long providerId;
    private Long quoteRequestId; 
    private Long serviceId;

    private String serviceDate;        
    private String serviceTimeSlot;  
    private String serviceAddress;  
    
    private Double customerlat;
    
    private Double customerlog;

    private String remarks;
    
    

	

	public Double getCustomerlat() {
		return customerlat;
	}

	public void setCustomerlat(Double customerlat) {
		this.customerlat = customerlat;
	}

	public Double getCustomerlog() {
		return customerlog;
	}

	public void setCustomerlog(Double customerlog) {
		this.customerlog = customerlog;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public Long getProviderId() {
		return providerId;
	}

	public void setProviderId(Long providerId) {
		this.providerId = providerId;
	}

	public Long getQuoteRequestId() {
		return quoteRequestId;
	}

	public void setQuoteRequestId(Long quoteRequestId) {
		this.quoteRequestId = quoteRequestId;
	}

	public Long getServiceId() {
		return serviceId;
	}

	public void setServiceId(Long serviceId) {
		this.serviceId = serviceId;
	}

	

	public String getServiceDate() {
		return serviceDate;
	}

	public void setServiceDate(String serviceDate) {
		this.serviceDate = serviceDate;
	}

	public String getServiceTimeSlot() {
		return serviceTimeSlot;
	}

	public void setServiceTimeSlot(String serviceTimeSlot) {
		this.serviceTimeSlot = serviceTimeSlot;
	}

	public String getServiceAddress() {
		return serviceAddress;
	}

	public void setServiceAddress(String serviceAddress) {
		this.serviceAddress = serviceAddress;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

    // getters and setters
    
    
}
