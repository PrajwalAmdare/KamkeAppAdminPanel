package com.KAMKEAPP.model;

import javax.persistence.Embeddable;

@Embeddable
public class Specification {
    private String specName;
    private String specValue;
	public String getSpecName() {
		return specName;
	}
	public void setSpecName(String specName) {
		this.specName = specName;
	}
	public String getSpecValue() {
		return specValue;
	}
	public void setSpecValue(String specValue) {
		this.specValue = specValue;
	}
    
}
