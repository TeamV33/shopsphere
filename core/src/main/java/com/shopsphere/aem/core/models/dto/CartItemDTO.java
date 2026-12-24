package com.shopsphere.aem.core.models.dto;

import java.util.Locale;

/**
 * Authoritative line item returned after validating SKU pricing and stock against JCR.
 */
public class CartItemDTO {

    private String sku;
    private String title;
    private double price;
    private int quantity;
    private String variant;
    private double lineTotal;
    private String imagePath;
    private boolean inStock;
    private int maxStock;

    public String getSku() {
        return sku;
    }

    public void setSku(final String sku) {
        this.sku = sku;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(final double price) {
        this.price = price;
    }

    public String getFormattedPrice() {
        return String.format(Locale.US, "$%.2f", price);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(final int quantity) {
        this.quantity = quantity;
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(final String variant) {
        this.variant = variant;
    }

    public double getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(final double lineTotal) {
        this.lineTotal = lineTotal;
    }

    public String getFormattedLineTotal() {
        return String.format(Locale.US, "$%.2f", lineTotal);
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(final String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(final boolean inStock) {
        this.inStock = inStock;
    }

    public int getMaxStock() {
        return maxStock;
    }

    public void setMaxStock(final int maxStock) {
        this.maxStock = maxStock;
    }
}
