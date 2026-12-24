package com.shopsphere.aem.core.models.dto;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Immutable representation of a ShopSphere catalog product sourced from DAM Content Fragments.
 */
public class ProductDTO {

    private String sku;
    private String title;
    private String slug;
    private String category;
    private String categoryLabel;
    private String brand;
    private double price;
    private double originalPrice;
    private double rating;
    private int reviewCount;
    private int stock;
    private String shortDescription;
    private String description;
    private List<String> specifications;
    private String imagePath;
    private boolean featured;
    private String badge;
    private List<String> variants;
    private String path;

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

    public String getSlug() {
        return slug;
    }

    public void setSlug(final String slug) {
        this.slug = slug;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(final String category) {
        this.category = category;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public void setCategoryLabel(final String categoryLabel) {
        this.categoryLabel = categoryLabel;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(final String brand) {
        this.brand = brand;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(final double price) {
        this.price = price;
    }

    public double getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(final double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public int getDiscountPercent() {
        if (originalPrice > price && originalPrice > 0) {
            return (int) Math.round(((originalPrice - price) / originalPrice) * 100.0);
        }
        return 0;
    }

    public String getFormattedPrice() {
        return String.format(Locale.US, "$%.2f", price);
    }

    public String getFormattedOriginalPrice() {
        return originalPrice > price ? String.format(Locale.US, "$%.2f", originalPrice) : "";
    }

    public double getRating() {
        return rating;
    }

    public void setRating(final double rating) {
        this.rating = rating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(final int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(final int stock) {
        this.stock = stock;
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(final String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public List<String> getSpecifications() {
        return specifications == null ? Collections.emptyList() : Collections.unmodifiableList(specifications);
    }

    public void setSpecifications(final List<String> specifications) {
        this.specifications = specifications;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(final String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(final boolean featured) {
        this.featured = featured;
    }

    public String getBadge() {
        return badge;
    }

    public void setBadge(final String badge) {
        this.badge = badge;
    }

    public List<String> getVariants() {
        return variants == null ? Collections.emptyList() : Collections.unmodifiableList(variants);
    }

    public String getDefaultVariant() {
        return (variants != null && !variants.isEmpty()) ? variants.get(0) : "Standard";
    }

    public void setVariants(final List<String> variants) {
        this.variants = variants;
    }

    public String getPath() {
        return path;
    }

    public void setPath(final String path) {
        this.path = path;
    }
}
