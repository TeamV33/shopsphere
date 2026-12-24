package com.shopsphere.aem.core.models.dto;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Authoritative shopping cart totals, shipping, tax, and promo evaluation summary.
 */
public class CartSummaryDTO {

    private List<CartItemDTO> items;
    private int itemCount;
    private double subtotal;
    private String discountCode;
    private double discountAmount;
    private double shipping;
    private double tax;
    private double total;
    private double freeShippingRemaining;
    private String promoMessage;

    public List<CartItemDTO> getItems() {
        return items == null ? Collections.emptyList() : Collections.unmodifiableList(items);
    }

    public void setItems(final List<CartItemDTO> items) {
        this.items = items;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(final int itemCount) {
        this.itemCount = itemCount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(final double subtotal) {
        this.subtotal = subtotal;
    }

    public String getFormattedSubtotal() {
        return String.format(Locale.US, "$%.2f", subtotal);
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(final String discountCode) {
        this.discountCode = discountCode;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(final double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public String getFormattedDiscountAmount() {
        return String.format(Locale.US, "$%.2f", discountAmount);
    }

    public double getShipping() {
        return shipping;
    }

    public void setShipping(final double shipping) {
        this.shipping = shipping;
    }

    public String getFormattedShipping() {
        return shipping == 0.0 ? "FREE" : String.format(Locale.US, "$%.2f", shipping);
    }

    public double getTax() {
        return tax;
    }

    public void setTax(final double tax) {
        this.tax = tax;
    }

    public String getFormattedTax() {
        return String.format(Locale.US, "$%.2f", tax);
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(final double total) {
        this.total = total;
    }

    public String getFormattedTotal() {
        return String.format(Locale.US, "$%.2f", total);
    }

    public double getFreeShippingRemaining() {
        return freeShippingRemaining;
    }

    public void setFreeShippingRemaining(final double freeShippingRemaining) {
        this.freeShippingRemaining = freeShippingRemaining;
    }

    public String getFormattedFreeShippingRemaining() {
        return String.format(Locale.US, "$%.2f", freeShippingRemaining);
    }

    public String getPromoMessage() {
        return promoMessage;
    }

    public void setPromoMessage(final String promoMessage) {
        this.promoMessage = promoMessage;
    }
}
