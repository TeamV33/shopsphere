package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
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
 * Sling Model powering the Search Results Page backed by QueryBuilder catalog search.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = ProductSearchModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class ProductSearchModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/product-search";

    @ValueMapValue
    @Default(values = "Search ShopSphere")
    private String title;

    @ValueMapValue
    @Default(values = "Search by product name, SKU, brand, or category.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "Search headphones, watches, jackets, SKU...")
    private String placeholder;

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

    private String query = "";
    private String category = "all";
    private String sort = "featured";
    private List<ProductDTO> results = Collections.emptyList();
    private List<CategoryDTO> categories = Collections.emptyList();

    @PostConstruct
    protected void init() {
        query = ShopSphereConstants.getQueryParam(request, "q", "");
        category = ShopSphereConstants.getQueryParam(request, "category", "all");
        sort = ShopSphereConstants.getQueryParam(request, "sort", "featured");

        if (productCatalogService != null) {
            categories = productCatalogService.getAllCategories();
            results = productCatalogService.searchProducts(query, category, sort, null, null);
        }
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public String getQuery() {
        return query;
    }

    public String getCategory() {
        return category;
    }

    public String getSort() {
        return sort;
    }

    public List<ProductDTO> getResults() {
        return Collections.unmodifiableList(results);
    }

    public int getResultCount() {
        return results.size();
    }

    public List<CategoryDTO> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public String getPdpBasePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(pdpBasePath, ShopSphereConstants.PDP_PATH);
    }

    public String getPlpPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(plpPath, ShopSphereConstants.PRODUCTS_PATH);
    }
}
