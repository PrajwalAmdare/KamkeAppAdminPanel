package com.KAMKEAPP.model;

import javax.persistence.Embeddable;

@Embeddable
public class WorkDetail {

    private String name;   // e.g., "Fan Installation"
    private String unit;   // e.g., "per unit", "per sq.ft"
    private Double price;  // e.g., 500.0

    public WorkDetail() {}

    public WorkDetail(String name, String unit, Double price) {
        this.name = name;
        this.unit = unit;
        this.price = price;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
