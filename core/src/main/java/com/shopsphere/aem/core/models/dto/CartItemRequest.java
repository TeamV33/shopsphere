package com.shopsphere.aem.core.models.dto;

/**
 * Inbound cart item payload submitted by the storefront client.
 */
public class CartItemRequest {

    private String sku;
    private int quantity;
    private String variant;

    public CartItemRequest() {
    }

    public CartItemRequest(final String sku, final int quantity, final String variant) {
        this.sku = sku;
        this.quantity = quantity;
        this.variant = variant;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(final String sku) {
        this.sku = sku;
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
}
