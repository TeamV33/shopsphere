package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ContactInquiryService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class ContactInquiryServiceImplTest {

    private final AemContext context = AppAemContext.newAemContext();
    private ContactInquiryService contactInquiryService;

    @BeforeEach
    void setup() {
        TestResolverHelper.registerDefaultConfig(context);
        context.registerService(ResourceResolverService.class, TestResolverHelper.nonClosingResolverService(context));
        contactInquiryService = context.registerInjectActivateService(new ContactInquiryServiceImpl());
    }

    @Test
    void testSubmitInquiryPersistsNode() {
        ContactInquiryService.InquiryResult result = contactInquiryService.submitInquiry(
                "Priya Nair", "priya@example.com", "Order Status", "ORD-12345678", "When will my order ship?");
        assertTrue(result.isSuccess());
        assertTrue(result.getInquiryId().startsWith("INQ-"));

        Resource saved = context.resourceResolver().getResource("/var/shopsphere/inquiries/" + result.getInquiryId());
        assertTrue(saved != null);
    }

    @Test
    void testSubmitInquiryRejectsInvalidEmail() {
        ContactInquiryService.InquiryResult result = contactInquiryService.submitInquiry(
                "Priya Nair", "invalid-email", "Support", "", "Hello");
        assertFalse(result.isSuccess());
    }
}
