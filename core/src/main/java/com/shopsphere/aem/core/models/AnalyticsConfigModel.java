package com.shopsphere.aem.core.models;

import com.day.cq.wcm.api.WCMMode;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;

import javax.annotation.PostConstruct;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Sling Model exposing sanitized Google Analytics 4 configuration when enabled outside Author edit mode.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class AnalyticsConfigModel {

    private static final Pattern VALID_GA_ID = Pattern.compile("^(G|GT|AW)-[A-Z0-9]+$");

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private ShopSphereConfigService configService;

    private String gaMeasurementId = "";
    private boolean gaEnabled;

    @PostConstruct
    protected void init() {
        if (configService == null) {
            return;
        }
        String candidate = StringUtils.trimToEmpty(configService.getGaMeasurementId()).toUpperCase(Locale.ROOT);
        if (!VALID_GA_ID.matcher(candidate).matches()) {
            return;
        }
        WCMMode mode = request != null ? WCMMode.fromRequest(request) : WCMMode.DISABLED;
        boolean authorEdit = mode == WCMMode.EDIT || mode == WCMMode.DESIGN;
        if (!authorEdit) {
            this.gaMeasurementId = candidate;
            this.gaEnabled = true;
        }
    }

    public String getGaMeasurementId() {
        return gaMeasurementId;
    }

    public boolean isGaEnabled() {
        return gaEnabled;
    }
}
