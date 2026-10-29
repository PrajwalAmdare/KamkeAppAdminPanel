package com.KAMKEAPP.DTOs;

public class ServiceSummaryDTO {
    private Long id;
    private String serviceName;
    private String category;
    private long providerCount;
    private boolean active;
    private String imageUrl;

    public ServiceSummaryDTO() {
    }

    public ServiceSummaryDTO(Long id, String serviceName, String category, long providerCount, boolean active, String imageUrl) {
        this.id = id;
        this.serviceName = serviceName;
        this.category = category;
        this.providerCount = providerCount;
        this.active = active;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getProviderCount() {
        return providerCount;
    }

    public void setProviderCount(long providerCount) {
        this.providerCount = providerCount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
