/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.persistence.Embeddable
 */
package com.KAMKEAPP.model;

import javax.persistence.Embeddable;

@Embeddable
public class Specification {
    private String specName;
    private String specValue;

    public String getSpecName() {
        return this.specName;
    }

    public void setSpecName(String specName) {
        this.specName = specName;
    }

    public String getSpecValue() {
        return this.specValue;
    }

    public void setSpecValue(String specValue) {
        this.specValue = specValue;
    }
}

