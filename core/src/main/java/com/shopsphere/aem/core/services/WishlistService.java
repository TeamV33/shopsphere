package com.shopsphere.aem.core.services;

import java.util.List;

/**
 * Persists and retrieves customer saved wishlist product SKUs in JCR.
 */
public interface WishlistService {

    List<String> getWishlistSkus(String customerEmail);

    List<String> toggleWishlistSku(String customerEmail, String sku);

    List<String> syncWishlistSkus(String customerEmail, List<String> skus);
}
