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
 * Sling Model for the ShopSphere responsive Hero Banner component.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = HeroBannerModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class HeroBannerModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/hero-banner";

    @ValueMapValue
    @Default(values = "WINTER 2026 COLLECTION")
    private String badgeText;

    @ValueMapValue
    @Default(values = "Elevate Everyday Living With Precision Commerce")
    private String title;

    @ValueMapValue
    @Default(values = "Discover flagship audio, smart wearables, sustainable apparel, and connected home essentials—delivered fast with enterprise reliability.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "Shop All Products")
    private String primaryCtaLabel;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PRODUCTS_PATH)
    private String primaryCtaLink;

    @ValueMapValue
    @Default(values = "Explore Categories")
    private String secondaryCtaLabel;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CATEGORIES_PATH)
    private String secondaryCtaLink;

    @ValueMapValue
    @Default(values = "/content/dam/shopsphere/images/hero-showcase.jpg")
    private String imagePath;

    @ValueMapValue
    @Default(values = "12+")
    private String statOneValue;

    @ValueMapValue
    @Default(values = "Flagship Products")
    private String statOneLabel;

    @ValueMapValue
    @Default(values = "4.8/5")
    private String statTwoValue;

    @ValueMapValue
    @Default(values = "Verified Rating")
    private String statTwoLabel;

    @ValueMapValue
    @Default(values = "\u20B91,999+")
    private String statThreeValue;

    @ValueMapValue
    @Default(values = "Free Shipping")
    private String statThreeLabel;

    public String getBadgeText() {
        return badgeText;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getPrimaryCtaLabel() {
        return primaryCtaLabel;
    }

    public String getPrimaryCtaLink() {
        return ShopSphereConstants.appendHtmlIfNeeded(primaryCtaLink, ShopSphereConstants.PRODUCTS_PATH);
    }

    public String getSecondaryCtaLabel() {
        return secondaryCtaLabel;
    }

    public String getSecondaryCtaLink() {
        return ShopSphereConstants.appendHtmlIfNeeded(secondaryCtaLink, ShopSphereConstants.CATEGORIES_PATH);
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getStatOneValue() {
        return statOneValue;
    }

    public String getStatOneLabel() {
        return statOneLabel;
    }

    public String getStatTwoValue() {
        return statTwoValue;
    }

    public String getStatTwoLabel() {
        return statTwoLabel;
    }

    public String getStatThreeValue() {
        return statThreeValue;
    }

    public String getStatThreeLabel() {
        return statThreeLabel;
    }
}
