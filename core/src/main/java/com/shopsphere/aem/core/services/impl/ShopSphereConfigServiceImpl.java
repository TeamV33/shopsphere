package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ShopSphereConfig;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;

/**
 * OSGi service exposing ShopSphere storefront configuration values.
 */
@Component(service = ShopSphereConfigService.class, immediate = true)
@Designate(ocd = ShopSphereConfig.class)
public class ShopSphereConfigServiceImpl implements ShopSphereConfigService {

    private ShopSphereConfig config;

    @Activate
    @Modified
    protected void activate(final ShopSphereConfig config) {
        this.config = config;
    }

    @Override
    public String getCatalogRootPath() {
        return config.catalogRootPath();
    }

    @Override
    public String getCategoryRootPath() {
        return config.categoryRootPath();
    }

    @Override
    public String getOrdersRootPath() {
        return config.ordersRootPath();
    }

    @Override
    public String getInquiriesRootPath() {
        return config.inquiriesRootPath();
    }

    @Override
    public String getInquiryWorkflowModelPath() {
        return config.inquiryWorkflowModelPath();
    }

    @Override
    public double getTaxRate() {
        return config.taxRate();
    }

    @Override
    public double getFreeShippingThreshold() {
        return config.freeShippingThreshold();
    }

    @Override
    public double getFlatShippingRate() {
        return config.flatShippingRate();
    }

    @Override
    public String getCurrencySymbol() {
        return config.currencySymbol();
    }

    @Override
    public String getSessionSecret() {
        return config.sessionSecret();
    }

    @Override
    public String getGaMeasurementId() {
        return config.gaMeasurementId();
    }
}
