package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import com.shopsphere.aem.core.models.dto.CategoryDTO;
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
 * Sling Model backing the ShopSphere global header navigation, search bar, account menu, and cart badge.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = HeaderModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class HeaderModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/header";

    @ValueMapValue
    @Default(values = "ShopSphere")
    private String brandName;

    @ValueMapValue
    @Default(values = "Curated Living & Tech")
    private String tagline;

    @ValueMapValue
    @Default(values = ShopSphereConstants.HOME_PATH)
    private String homePath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PRODUCTS_PATH)
    private String productsPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CATEGORIES_PATH)
    private String categoriesPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.ABOUT_PATH)
    private String aboutPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CONTACT_PATH)
    private String contactPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.SEARCH_PATH)
    private String searchPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CART_PATH)
    private String cartPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.LOGIN_PATH)
    private String loginPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.REGISTER_PATH)
    private String registerPath;

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private ProductCatalogService productCatalogService;

    private List<CategoryDTO> categories = Collections.emptyList();
    private String currentQuery = "";

    @PostConstruct
    protected void init() {
        if (productCatalogService != null) {
            categories = productCatalogService.getAllCategories();
        }
        currentQuery = ShopSphereConstants.getQueryParam(request, "q", "");
    }

    public String getBrandName() {
        return brandName;
    }

    public String getTagline() {
        return tagline;
    }

    public String getHomePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(homePath, ShopSphereConstants.HOME_PATH);
    }

    public String getProductsPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(productsPath, ShopSphereConstants.PRODUCTS_PATH);
    }

    public String getCategoriesPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(categoriesPath, ShopSphereConstants.CATEGORIES_PATH);
    }

    public String getAboutPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(aboutPath, ShopSphereConstants.ABOUT_PATH);
    }

    public String getContactPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(contactPath, ShopSphereConstants.CONTACT_PATH);
    }

    public String getSearchPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(searchPath, ShopSphereConstants.SEARCH_PATH);
    }

    public String getCartPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(cartPath, ShopSphereConstants.CART_PATH);
    }

    public String getLoginPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(loginPath, ShopSphereConstants.LOGIN_PATH);
    }

    public String getRegisterPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(registerPath, ShopSphereConstants.REGISTER_PATH);
    }

    public List<CategoryDTO> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public String getCurrentQuery() {
        return currentQuery;
    }
}
