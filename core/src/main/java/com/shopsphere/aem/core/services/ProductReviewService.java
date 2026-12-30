package com.shopsphere.aem.core.services;

import java.util.Map;

/**
 * Stores and aggregates verified customer product reviews per SKU in JCR.
 */
public interface ProductReviewService {

    Map<String, Object> getReviewsForSku(String sku);

    Map<String, Object> submitReview(String sku, String authorName, int rating, String title, String comment);
}
