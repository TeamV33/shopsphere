package com.shopsphere.aem.core.services;

/**
 * Exposes resolved OSGi configuration values for ShopSphere services and models.
 */
public interface ShopSphereConfigService {

    String getCatalogRootPath();

    String getCategoryRootPath();

    String getOrdersRootPath();

    String getInquiriesRootPath();

    String getInquiryWorkflowModelPath();

    double getTaxRate();

    double getFreeShippingThreshold();

    double getFlatShippingRate();

    String getCurrencySymbol();

    String getSessionSecret();

    String getGaMeasurementId();
}
