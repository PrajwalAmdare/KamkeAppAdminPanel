package com.KAMKEAPP.DTOs;

import java.util.List;

import com.KAMKEAPP.model.SellerProduct;

public class ProductViewResponseDTO {
    private String message;
    private List<SellerProduct> topProducts;

    public ProductViewResponseDTO(String message, List<SellerProduct> topProducts) {
        this.message = message;
        this.topProducts = topProducts;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<SellerProduct> getTopProducts() { return topProducts; }
    public void setTopProducts(List<SellerProduct> topProducts) { this.topProducts = topProducts; }
}

