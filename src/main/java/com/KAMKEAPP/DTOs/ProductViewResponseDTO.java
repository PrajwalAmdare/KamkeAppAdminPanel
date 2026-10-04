/*
 * Decompiled with CFR 0.152.
 */
package com.KAMKEAPP.DTOs;

import com.KAMKEAPP.model.SellerProduct;
import java.util.List;

public class ProductViewResponseDTO {
    private String message;
    private List<SellerProduct> topProducts;

    public ProductViewResponseDTO(String message, List<SellerProduct> topProducts) {
        this.message = message;
        this.topProducts = topProducts;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<SellerProduct> getTopProducts() {
        return this.topProducts;
    }

    public void setTopProducts(List<SellerProduct> topProducts) {
        this.topProducts = topProducts;
    }
}

