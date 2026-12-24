package com.shopsphere.aem.core.models;

import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;

/**
 * Shared site paths, endpoints, and request parameter helpers for ShopSphere Sling Models.
 */
public final class ShopSphereConstants {

    public static final String SITE_ROOT = "/content/shopsphere/us/en";
    public static final String HOME_PATH = SITE_ROOT + ".html";
    public static final String PRODUCTS_PATH = SITE_ROOT + "/products.html";
    public static final String PDP_PATH = SITE_ROOT + "/product-details.html";
    public static final String CATEGORIES_PATH = SITE_ROOT + "/categories.html";
    public static final String SEARCH_PATH = SITE_ROOT + "/search.html";
    public static final String CART_PATH = SITE_ROOT + "/cart.html";
    public static final String CONTACT_PATH = SITE_ROOT + "/contact-us.html";
    public static final String REGISTER_PATH = SITE_ROOT + "/register.html";
    public static final String LOGIN_PATH = SITE_ROOT + "/login.html";
    public static final String ABOUT_PATH = SITE_ROOT + "/about-us.html";

    private ShopSphereConstants() {
    }

    public static String getQueryParam(final SlingHttpServletRequest request, final String name, final String defaultValue) {
        if (request == null) {
            return defaultValue;
        }
        String value = request.getParameter(name);
        return StringUtils.isNotBlank(value) ? value.trim() : defaultValue;
    }

    public static String appendHtmlIfNeeded(final String path, final String fallback) {
        String candidate = StringUtils.defaultIfBlank(path, fallback);
        if (StringUtils.startsWith(candidate, "/content/")
                && !candidate.endsWith(".html")
                && !candidate.contains(".html?")
                && !candidate.contains("#")) {
            return candidate + ".html";
        }
        return candidate;
    }
}
