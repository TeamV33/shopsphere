package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class ProductCatalogServiceImplTest {

    private final AemContext context = AppAemContext.newAemContext();
    private ProductCatalogService catalogService;

    @BeforeEach
    void setup() {
        TestResolverHelper.registerDefaultConfig(context);
        context.registerService(com.shopsphere.aem.core.services.ResourceResolverService.class,
                TestResolverHelper.nonClosingResolverService(context));

        createCategory("electronics", "Electronics", 1);
        createCategory("fashion", "Fashion", 2);

        createProduct("aerosound", "SS-EL-101", "AeroSound Pro ANC", "electronics", "AeroAudio", 18999.0, 24999.0, 4.9, 10, true);
        createProduct("pulsewatch", "SS-EL-102", "PulseWatch Ultra 2", "electronics", "PulseTech", 24999.0, 24999.0, 4.8, 5, true);
        createProduct("overcoat", "SS-FA-201", "Nordic Merino Overcoat", "fashion", "Nordic Atelier", 12999.0, 16999.0, 4.7, 0, false);

        catalogService = context.registerInjectActivateService(new ProductCatalogServiceImpl());
    }

    @Test
    void testGetAllProductsAndCategories() {
        List<ProductDTO> products = catalogService.getAllProducts();
        assertEquals(3, products.size());

        List<CategoryDTO> categories = catalogService.getAllCategories();
        assertEquals(2, categories.size());
        assertEquals("electronics", categories.get(0).getCategoryId());
        assertEquals(2, categories.get(0).getProductCount());
        assertEquals(1, categories.get(1).getProductCount());
    }

    @Test
    void testSearchAndSortProducts() {
        List<ProductDTO> electronicsAsc = catalogService.searchProducts("", "electronics", "price-asc", null, null);
        assertEquals(2, electronicsAsc.size());
        assertEquals("SS-EL-101", electronicsAsc.get(0).getSku());

        List<ProductDTO> queryMatch = catalogService.searchProducts("Merino", "all", "featured", null, null);
        assertEquals(1, queryMatch.size());
        assertEquals("SS-FA-201", queryMatch.get(0).getSku());
        assertFalse(queryMatch.get(0).isInStock());
    }

    @Test
    void testGetProductBySkuAndRelated() {
        Optional<ProductDTO> found = catalogService.getProductBySku("ss-el-101");
        assertTrue(found.isPresent());
        assertEquals(24, found.get().getDiscountPercent());
        assertEquals("\u20B918,999", found.get().getFormattedPrice());

        List<ProductDTO> related = catalogService.getRelatedProducts("SS-EL-101", 2);
        assertEquals(2, related.size());
        assertTrue(related.stream().noneMatch(p -> "SS-EL-101".equals(p.getSku())));
    }

    private void createCategory(final String id, final String title, final int order) {
        String base = "/content/dam/shopsphere/categories/" + id;
        context.create().resource(base, "jcr:primaryType", "dam:Asset");
        context.create().resource(base + "/jcr:content", "jcr:primaryType", "dam:AssetContent", "contentFragment", true);
        context.create().resource(base + "/jcr:content/metadata", "jcr:primaryType", "nt:unstructured");
        context.create().resource(base + "/jcr:content/data/master",
                "jcr:primaryType", "nt:unstructured",
                "categoryId", id,
                "title", title,
                "displayOrder", order,
                "featured", true);
    }

    private void createProduct(final String slug, final String sku, final String title, final String category,
            final String brand, final double price, final double origPrice, final double rating,
            final int stock, final boolean featured) {
        String base = "/content/dam/shopsphere/products/" + slug;
        context.create().resource(base, "jcr:primaryType", "dam:Asset");
        context.create().resource(base + "/jcr:content", "jcr:primaryType", "dam:AssetContent", "contentFragment", true);
        context.create().resource(base + "/jcr:content/metadata", "jcr:primaryType", "nt:unstructured");
        context.create().resource(base + "/jcr:content/data/master",
                "jcr:primaryType", "nt:unstructured",
                "sku", sku,
                "title", title,
                "slug", slug,
                "category", category,
                "brand", brand,
                "price", price,
                "originalPrice", origPrice,
                "rating", rating,
                "reviewCount", 50,
                "stock", stock,
                "featured", featured,
                "variants", new String[] { "Black", "Silver" });
    }
}
