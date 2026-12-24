package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;

/**
 * Sling Model powering both the Home Page Featured Grid and the Product Listing Page (PLP).
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = ProductCatalogModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class ProductCatalogModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/product-catalog";

    @ValueMapValue
    @Default(values = "Shop Our Catalog")
    private String title;

    @ValueMapValue
    @Default(values = "Curated enterprise-grade technology, apparel, and everyday gear.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "plp")
    private String mode;

    @ValueMapValue
    @Default(intValues = 12)
    private int maxItems;

    @ValueMapValue
    @Default(values = "all")
    private String defaultCategory;

    @ValueMapValue
    @Default(booleanValues = true)
    private boolean showFilters;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PDP_PATH)
    private String pdpBasePath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PRODUCTS_PATH)
    private String plpPath;

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private ProductCatalogService productCatalogService;

    private List<ProductDTO> products = Collections.emptyList();
    private List<CategoryDTO> categories = Collections.emptyList();
    private String selectedCategory = "all";
    private String selectedSort = "featured";

    @PostConstruct
    protected void init() {
        selectedCategory = ShopSphereConstants.getQueryParam(request, "category", defaultCategory);
        selectedSort = ShopSphereConstants.getQueryParam(request, "sort", "featured");
        String query = ShopSphereConstants.getQueryParam(request, "q", "");

        if (productCatalogService == null) {
            return;
        }
        categories = productCatalogService.getAllCategories();

        if ("featured".equalsIgnoreCase(mode) && StringUtils.isBlank(query)) {
            products = productCatalogService.getFeaturedProducts(maxItems > 0 ? maxItems : 4);
        } else {
            List<ProductDTO> matched = productCatalogService.searchProducts(query, selectedCategory, selectedSort, null, null);
            if (maxItems > 0 && matched.size() > maxItems) {
                products = matched.subList(0, maxItems);
            } else {
                products = matched;
            }
        }
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getMode() {
        return mode;
    }

    public boolean isFeaturedMode() {
        return "featured".equalsIgnoreCase(mode);
    }

    public int getMaxItems() {
        return maxItems;
    }

    public boolean isShowFilters() {
        return showFilters && !isFeaturedMode();
    }

    public String getPdpBasePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(pdpBasePath, ShopSphereConstants.PDP_PATH);
    }

    public String getPlpPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(plpPath, ShopSphereConstants.PRODUCTS_PATH);
    }

    public List<ProductDTO> getProducts() {
        return Collections.unmodifiableList(products);
    }

    public List<CategoryDTO> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public String getSelectedCategory() {
        return selectedCategory;
    }

    public String getSelectedSort() {
        return selectedSort;
    }
}
