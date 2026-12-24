package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

/**
 * Sling Model exposing checkout thresholds, pricing configuration, and navigation links for Shopping Cart.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = ShoppingCartModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class ShoppingCartModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/shopping-cart";

    @ValueMapValue
    @Default(values = "Your Shopping Cart")
    private String title;

    @ValueMapValue
    @Default(values = "Review your selected items, apply promo codes (WELCOME15, SAVE10, FREESHIP), and complete checkout.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "Your shopping cart is currently empty.")
    private String emptyMessage;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PRODUCTS_PATH)
    private String continueShoppingPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PDP_PATH)
    private String pdpBasePath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.LOGIN_PATH)
    private String loginPath;

    @OSGiService
    private ShopSphereConfigService configService;

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getEmptyMessage() {
        return emptyMessage;
    }

    public String getContinueShoppingPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(continueShoppingPath, ShopSphereConstants.PRODUCTS_PATH);
    }

    public String getPdpBasePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(pdpBasePath, ShopSphereConstants.PDP_PATH);
    }

    public String getLoginPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(loginPath, ShopSphereConstants.LOGIN_PATH);
    }

    public double getFreeShippingThreshold() {
        return configService != null ? configService.getFreeShippingThreshold() : 1999.0;
    }

    public double getFlatShippingRate() {
        return configService != null ? configService.getFlatShippingRate() : 99.0;
    }

    public double getTaxRate() {
        return configService != null ? configService.getTaxRate() : 0.08;
    }

    public String getCurrencySymbol() {
        return configService != null ? configService.getCurrencySymbol() : "\u20B9";
    }
}
