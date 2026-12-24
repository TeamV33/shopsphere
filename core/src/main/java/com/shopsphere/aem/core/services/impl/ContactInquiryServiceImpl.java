package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ContactInquiryService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceUtil;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Persists Contact Us inquiries under /var/shopsphere/inquiries and triggers AEM Workflow routing.
 */
@Component(service = ContactInquiryService.class)
public class ContactInquiryServiceImpl implements ContactInquiryService {

    private static final Logger LOG = LoggerFactory.getLogger(ContactInquiryServiceImpl.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Reference
    private ResourceResolverService resourceResolverService;

    @Reference
    private ShopSphereConfigService configService;

    @Override
    public InquiryResult submitInquiry(final String name, final String email, final String subject,
            final String orderNumber, final String message) {
        String cleanName = StringUtils.trimToEmpty(name);
        String cleanEmail = StringUtils.trimToEmpty(email);
        String cleanSubject = StringUtils.trimToEmpty(subject);
        String cleanOrder = StringUtils.trimToEmpty(orderNumber);
        String cleanMessage = StringUtils.trimToEmpty(message);

        if (StringUtils.isBlank(cleanName) || StringUtils.isBlank(cleanEmail)
                || StringUtils.isBlank(cleanSubject) || StringUtils.isBlank(cleanMessage)) {
            return new InquiryResult(false, "", false, "Please fill in your name, email, subject, and message.");
        }
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return new InquiryResult(false, "", false, "Please enter a valid email address.");
        }

        String inquiryId = "INQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource root = ResourceUtil.getOrCreateResource(
                    resolver, configService.getInquiriesRootPath(),
                    Collections.singletonMap("jcr:primaryType", "sling:Folder"),
                    "sling:Folder", true);

            Map<String, Object> props = new HashMap<>();
            props.put("jcr:primaryType", "nt:unstructured");
            props.put("inquiryId", inquiryId);
            props.put("recordType", "INQUIRY");
            props.put("name", cleanName);
            props.put("email", cleanEmail);
            props.put("subject", cleanSubject);
            props.put("orderNumber", cleanOrder);
            props.put("message", cleanMessage);
            props.put("status", "SUBMITTED");
            props.put("workflowStatus", "PENDING");
            props.put("createdAt", Calendar.getInstance());

            Resource inquiryNode = resolver.create(root, inquiryId, props);
            resolver.commit();

            Map<String, Object> wfMeta = new HashMap<>();
            wfMeta.put("workflowTitle", "ShopSphere Inquiry " + inquiryId);
            wfMeta.put("recordType", "INQUIRY");
            boolean workflowStarted = ShopSphereWorkflowSupport.startWorkflow(
                    resolver, configService.getInquiryWorkflowModelPath(), inquiryNode.getPath(), wfMeta);

            LOG.info("Inquiry {} submitted by {} (workflowStarted={})", inquiryId, cleanEmail, workflowStarted);
            return new InquiryResult(true, inquiryId, workflowStarted,
                    "Thank you! Your inquiry has been received and routed to our support team.");
        } catch (LoginException | PersistenceException e) {
            LOG.error("Failed to persist contact inquiry {}", inquiryId, e);
            return new InquiryResult(false, "", false, "Unable to submit inquiry at this time.");
        }
    }
}
