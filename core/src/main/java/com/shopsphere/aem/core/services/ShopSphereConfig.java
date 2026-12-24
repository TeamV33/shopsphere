package com.shopsphere.aem.core.services;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

/**
 * OSGi configuration definition for the ShopSphere e-commerce storefront.
 */
@ObjectClassDefinition(
    name = "ShopSphere Storefront Configuration",
    description = "Configures JCR paths, pricing rules, workflows, and session security for ShopSphere."
)
public @interface ShopSphereConfig {

    @AttributeDefinition(name = "Catalog Root Path", description = "DAM root path containing Product Content Fragments.")
    String catalogRootPath() default "/content/dam/shopsphere/products";

    @AttributeDefinition(name = "Category Root Path", description = "DAM root path containing Category Content Fragments.")
    String categoryRootPath() default "/content/dam/shopsphere/categories";

    @AttributeDefinition(name = "Orders Root Path", description = "JCR path where placed orders are persisted.")
    String ordersRootPath() default "/var/shopsphere/orders";

    @AttributeDefinition(name = "Inquiries Root Path", description = "JCR path where contact inquiries are persisted.")
    String inquiriesRootPath() default "/var/shopsphere/inquiries";

    @AttributeDefinition(name = "Inquiry Workflow Model Path", description = "Runtime workflow model path triggered on inquiries and orders.")
    String inquiryWorkflowModelPath() default "/var/workflow/models/shopsphere-inquiry-review";

    @AttributeDefinition(name = "Tax Rate", description = "Sales tax decimal rate (e.g. 0.08 for 8%).")
    double taxRate() default 0.08;

    @AttributeDefinition(name = "Free Shipping Threshold", description = "Minimum order subtotal for free shipping.")
    double freeShippingThreshold() default 1999.0;

    @AttributeDefinition(name = "Flat Shipping Rate", description = "Shipping fee when order is below free shipping threshold.")
    double flatShippingRate() default 99.0;

    @AttributeDefinition(name = "Currency Symbol", description = "Display currency symbol.")
    String currencySymbol() default "\u20B9";

    @AttributeDefinition(name = "Session Signing Secret", description = "HMAC secret used to sign customer session cookies.")
    String sessionSecret() default "ShopSphere-Enterprise-AEM-2026-SecretKey";

    @AttributeDefinition(name = "Google Analytics 4 Measurement ID", description = "Optional GA4 Measurement ID (e.g. G-XXXXXXXXXX) to enable traffic analytics.")
    String gaMeasurementId() default "";
}
