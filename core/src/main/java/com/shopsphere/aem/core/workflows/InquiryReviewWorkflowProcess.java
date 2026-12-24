package com.shopsphere.aem.core.workflows;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.shopsphere.aem.core.services.ResourceResolverService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Locale;

/**
 * Custom AEM WorkflowProcess step that classifies and marks ShopSphere inquiries and orders as reviewed.
 */
@Component(
    service = WorkflowProcess.class,
    property = {
        "process.label=ShopSphere Inquiry & Order Review Process"
    }
)
public class InquiryReviewWorkflowProcess implements WorkflowProcess {

    private static final Logger LOG = LoggerFactory.getLogger(InquiryReviewWorkflowProcess.class);

    @Reference(cardinality = ReferenceCardinality.OPTIONAL)
    private ResourceResolverService resourceResolverService;

    @Override
    public void execute(final WorkItem workItem, final WorkflowSession workflowSession, final MetaDataMap args)
            throws WorkflowException {
        if (workItem == null || workItem.getWorkflowData() == null || workItem.getWorkflowData().getPayload() == null) {
            return;
        }
        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        if (StringUtils.isBlank(payloadPath)) {
            return;
        }

        ResourceResolver wfResolver = workflowSession != null ? workflowSession.adaptTo(ResourceResolver.class) : null;
        if (wfResolver != null && wfResolver.getResource(payloadPath) != null) {
            updatePayloadResource(wfResolver, payloadPath, true);
            return;
        }

        if (resourceResolverService != null) {
            try (ResourceResolver serviceResolver = resourceResolverService.getServiceResolver()) {
                updatePayloadResource(serviceResolver, payloadPath, true);
            } catch (LoginException e) {
                throw new WorkflowException("Unable to obtain service resolver for payload " + payloadPath, e);
            }
        }
    }

    private void updatePayloadResource(final ResourceResolver resolver, final String payloadPath, final boolean commit)
            throws WorkflowException {
        Resource payload = resolver.getResource(payloadPath);
        if (payload == null) {
            LOG.warn("Workflow payload resource not found at {}", payloadPath);
            return;
        }
        ModifiableValueMap props = payload.adaptTo(ModifiableValueMap.class);
        if (props == null) {
            return;
        }

        String recordType = props.get("recordType", "INQUIRY");
        String subject = props.get("subject", "").toLowerCase(Locale.ROOT);
        String orderNumber = props.get("orderNumber", "");

        String assignedTeam;
        if ("ORDER".equalsIgnoreCase(recordType) || StringUtils.isNotBlank(orderNumber)) {
            assignedTeam = "Order Fulfillment";
        } else if (subject.contains("billing") || subject.contains("refund") || subject.contains("urgent")) {
            assignedTeam = "Priority Support";
        } else {
            assignedTeam = "Customer Care";
        }

        props.put("workflowStatus", "REVIEWED");
        props.put("assignedTeam", assignedTeam);
        props.put("reviewedBy", "shopsphere-workflow");
        props.put("reviewedAt", Calendar.getInstance());

        if (commit && resolver.hasChanges()) {
            try {
                resolver.commit();
            } catch (PersistenceException e) {
                throw new WorkflowException("Failed saving workflow review metadata for " + payloadPath, e);
            }
        }
        LOG.info("Processed ShopSphere workflow payload {} -> team={}", payloadPath, assignedTeam);
    }
}
