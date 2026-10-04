/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

public class ServiceProviderStatsDTO {
    private long searchAppearances;
    private long totalViews;
    private long uniqueCustomerViews;
    private long callsReceived;

    public ServiceProviderStatsDTO(long searchAppearances, long totalViews, long callsReceived) {
        this.searchAppearances = searchAppearances;
        this.totalViews = totalViews;
        this.callsReceived = callsReceived;
    }

    public long getSearchAppearances() {
        return this.searchAppearances;
    }

    public void setSearchAppearances(long searchAppearances) {
        this.searchAppearances = searchAppearances;
    }

    public long getTotalViews() {
        return this.totalViews;
    }

    public void setTotalViews(long totalViews) {
        this.totalViews = totalViews;
    }

    public long getUniqueCustomerViews() {
        return this.uniqueCustomerViews;
    }

    public void setUniqueCustomerViews(long uniqueCustomerViews) {
        this.uniqueCustomerViews = uniqueCustomerViews;
    }

    public long getCallsReceived() {
        return this.callsReceived;
    }

    public void setCallsReceived(long callsReceived) {
        this.callsReceived = callsReceived;
    }
}

