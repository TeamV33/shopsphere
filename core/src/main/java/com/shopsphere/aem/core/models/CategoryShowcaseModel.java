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
 * Sling Model powering category cards and filtered category landing views.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = CategoryShowcaseModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class CategoryShowcaseModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/category-showcase";

    @ValueMapValue
    @Default(values = "Browse by Category")
    private String title;

    @ValueMapValue
    @Default(values = "Explore specialized collections crafted for work, wellness, and home.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "landing")
    private String mode;

    @ValueMapValue
    @Default(values = "all")
    private String defaultCategory;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CATEGORIES_PATH)
    private String categoriesPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PDP_PATH)
    private String pdpBasePath;

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private ProductCatalogService productCatalogService;

    private List<CategoryDTO> categories = Collections.emptyList();
    private List<ProductDTO> categoryProducts = Collections.emptyList();
    private CategoryDTO activeCategory;
    private String selectedCategory = "all";

    @PostConstruct
    protected void init() {
        selectedCategory = ShopSphereConstants.getQueryParam(request, "category", defaultCategory);
        if (productCatalogService == null) {
            return;
        }
        categories = productCatalogService.getAllCategories();
        if (StringUtils.isNotBlank(selectedCategory) && !"all".equalsIgnoreCase(selectedCategory)) {
            activeCategory = categories.stream()
                    .filter(c -> selectedCategory.equalsIgnoreCase(c.getCategoryId()))
                    .findFirst()
                    .orElse(null);
        }
        if ("landing".equalsIgnoreCase(mode)) {
            categoryProducts = productCatalogService.searchProducts("", selectedCategory, "featured", null, null);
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

    public boolean isLandingMode() {
        return "landing".equalsIgnoreCase(mode);
    }

    public String getSelectedCategory() {
        return selectedCategory;
    }

    public CategoryDTO getActiveCategory() {
        return activeCategory;
    }

    public List<CategoryDTO> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public List<ProductDTO> getCategoryProducts() {
        return Collections.unmodifiableList(categoryProducts);
    }

    public String getCategoriesPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(categoriesPath, ShopSphereConstants.CATEGORIES_PATH);
    }

    public String getPdpBasePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(pdpBasePath, ShopSphereConstants.PDP_PATH);
    }
}
