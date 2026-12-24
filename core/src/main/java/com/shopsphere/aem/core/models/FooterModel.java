package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

/**
 * Sling Model backing the ShopSphere multi-column enterprise footer.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = FooterModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class FooterModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/footer";

    @ValueMapValue
    @Default(values = "ShopSphere")
    private String brandName;

    @ValueMapValue
    @Default(values = "Curated electronics, modern apparel, and smart living essentials engineered for everyday performance.")
    private String brandDescription;

    @ValueMapValue
    @Default(values = "support@shopsphere.com")
    private String supportEmail;

    @ValueMapValue
    @Default(values = "+1 (800) 555-0199")
    private String supportPhone;

    @ValueMapValue
    @Default(values = "345 Park Avenue, San Jose, CA 95110")
    private String address;

    @ValueMapValue
    @Default(values = "2026 ShopSphere Enterprise Commerce. Built on Adobe Experience Manager.")
    private String copyrightText;

    public String getBrandName() {
        return brandName;
    }

    public String getBrandDescription() {
        return brandDescription;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public String getSupportPhone() {
        return supportPhone;
    }

    public String getAddress() {
        return address;
    }

    public String getCopyrightText() {
        return copyrightText;
    }

    public String getHomePath() {
        return ShopSphereConstants.HOME_PATH;
    }

    public String getProductsPath() {
        return ShopSphereConstants.PRODUCTS_PATH;
    }

    public String getCategoriesPath() {
        return ShopSphereConstants.CATEGORIES_PATH;
    }

    public String getSearchPath() {
        return ShopSphereConstants.SEARCH_PATH;
    }

    public String getCartPath() {
        return ShopSphereConstants.CART_PATH;
    }

    public String getAboutPath() {
        return ShopSphereConstants.ABOUT_PATH;
    }

    public String getContactPath() {
        return ShopSphereConstants.CONTACT_PATH;
    }

    public String getLoginPath() {
        return ShopSphereConstants.LOGIN_PATH;
    }

    public String getRegisterPath() {
        return ShopSphereConstants.REGISTER_PATH;
    }
}
