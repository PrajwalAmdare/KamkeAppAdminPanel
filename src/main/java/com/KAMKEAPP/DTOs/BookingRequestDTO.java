/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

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
        return this.customerlat;
    }

    public void setCustomerlat(Double customerlat) {
        this.customerlat = customerlat;
    }

    public Double getCustomerlog() {
        return this.customerlog;
    }

    public void setCustomerlog(Double customerlog) {
        this.customerlog = customerlog;
    }

    public Long getCustomerId() {
        return this.customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getProviderId() {
        return this.providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public Long getQuoteRequestId() {
        return this.quoteRequestId;
    }

    public void setQuoteRequestId(Long quoteRequestId) {
        this.quoteRequestId = quoteRequestId;
    }

    public Long getServiceId() {
        return this.serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceDate() {
        return this.serviceDate;
    }

    public void setServiceDate(String serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getServiceTimeSlot() {
        return this.serviceTimeSlot;
    }

    public void setServiceTimeSlot(String serviceTimeSlot) {
        this.serviceTimeSlot = serviceTimeSlot;
    }

    public String getServiceAddress() {
        return this.serviceAddress;
    }

    public void setServiceAddress(String serviceAddress) {
        this.serviceAddress = serviceAddress;
    }

    public String getRemarks() {
        return this.remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}

