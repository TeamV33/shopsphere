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
 * Sling Model powering both the Customer Login and Customer Registration pages.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = AuthFormModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class AuthFormModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/auth-form";

    @ValueMapValue
    @Default(values = "login")
    private String mode;

    @ValueMapValue
    private String title;

    @ValueMapValue
    private String subtitle;

    @ValueMapValue
    @Default(values = ShopSphereConstants.HOME_PATH)
    private String redirectPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.LOGIN_PATH)
    private String loginPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.REGISTER_PATH)
    private String registerPath;

    public String getMode() {
        return "register".equalsIgnoreCase(mode) ? "register" : "login";
    }

    public boolean isRegisterMode() {
        return "register".equalsIgnoreCase(mode);
    }

    public String getTitle() {
        if (title != null && !title.trim().isEmpty()) {
            return title;
        }
        return isRegisterMode() ? "Create Your ShopSphere Account" : "Welcome Back to ShopSphere";
    }

    public String getSubtitle() {
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            return subtitle;
        }
        return isRegisterMode()
                ? "Join ShopSphere for faster checkout, order tracking, and exclusive member offers."
                : "Sign in with your ShopSphere customer account to manage orders and checkout faster.";
    }

    public String getRedirectPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(redirectPath, ShopSphereConstants.HOME_PATH);
    }

    public String getLoginPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(loginPath, ShopSphereConstants.LOGIN_PATH);
    }

    public String getRegisterPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(registerPath, ShopSphereConstants.REGISTER_PATH);
    }
}
