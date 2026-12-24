package com.shopsphere.aem.core.services;

import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;

import java.util.List;
import java.util.Optional;

/**
 * Catalog service querying Product and Category Content Fragments via AEM QueryBuilder and JCR.
 */
public interface ProductCatalogService {

    List<ProductDTO> getAllProducts();

    List<ProductDTO> getFeaturedProducts(int limit);

    List<ProductDTO> searchProducts(String query, String category, String sortBy, Double minPrice, Double maxPrice);

    Optional<ProductDTO> getProductBySku(String sku);

    List<ProductDTO> getRelatedProducts(String sku, int limit);

    List<CategoryDTO> getAllCategories();
}
