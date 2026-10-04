/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Embeddable
 */
package com.KAMKEAPP.model;

import javax.persistence.Embeddable;

@Embeddable
public class WorkDetail {
    private String name;
    private String unit;
    private Double price;

    public WorkDetail() {
    }

    public WorkDetail(String name, String unit, Double price) {
        this.name = name;
        this.unit = unit;
        this.price = price;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return this.unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}

