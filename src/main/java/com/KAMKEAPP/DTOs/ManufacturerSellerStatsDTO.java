/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import java.util.Map;

public class ManufacturerSellerStatsDTO {
    private long sellerCount;
    private Map<String, Long> sellerTypeCounts;
    private String leastSellingArea;
    private String maxSellingArea;

    public ManufacturerSellerStatsDTO(long sellerCount, Map<String, Long> sellerTypeCounts, String leastSellingArea, String maxSellingArea) {
        this.sellerCount = sellerCount;
        this.sellerTypeCounts = sellerTypeCounts;
        this.leastSellingArea = leastSellingArea;
        this.maxSellingArea = maxSellingArea;
    }

    public long getSellerCount() {
        return this.sellerCount;
    }

    public void setSellerCount(long sellerCount) {
        this.sellerCount = sellerCount;
    }

    public Map<String, Long> getSellerTypeCounts() {
        return this.sellerTypeCounts;
    }

    public void setSellerTypeCounts(Map<String, Long> sellerTypeCounts) {
        this.sellerTypeCounts = sellerTypeCounts;
    }

    public String getLeastSellingArea() {
        return this.leastSellingArea;
    }

    public void setLeastSellingArea(String leastSellingArea) {
        this.leastSellingArea = leastSellingArea;
    }

    public String getMaxSellingArea() {
        return this.maxSellingArea;
    }

    public void setMaxSellingArea(String maxSellingArea) {
        this.maxSellingArea = maxSellingArea;
    }
}

