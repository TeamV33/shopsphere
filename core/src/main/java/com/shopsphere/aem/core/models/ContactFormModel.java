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
 * Sling Model for the Contact Us form and customer support details component.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = ContactFormModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class ContactFormModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/contact-form";

    @ValueMapValue
    @Default(values = "Get in Touch With ShopSphere")
    private String title;

    @ValueMapValue
    @Default(values = "Have questions about an order, product warranty, or enterprise partnership? Our team responds within 24 hours.")
    private String subtitle;

    @ValueMapValue
    @Default(values = "support@shopsphere.in")
    private String supportEmail;

    @ValueMapValue
    @Default(values = "+91 80 4123 7890")
    private String supportPhone;

    @ValueMapValue
    @Default(values = "100 Feet Road, Indiranagar, Bengaluru 560038")
    private String officeAddress;

    @ValueMapValue
    @Default(values = "Mon - Sat: 9:00 AM - 8:00 PM IST")
    private String supportHours;

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public String getSupportPhone() {
        return supportPhone;
    }

    public String getOfficeAddress() {
        return officeAddress;
    }

    public String getSupportHours() {
        return supportHours;
    }
}
