package com.shopsphere.aem.core.services.impl;

import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.model.WorkflowModel;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.ResourceResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Shared helper for starting AEM Granite workflows against JCR payload paths.
 */
final class ShopSphereWorkflowSupport {

    private static final Logger LOG = LoggerFactory.getLogger(ShopSphereWorkflowSupport.class);
    private static final String FALLBACK_CONF_MODEL = "/conf/global/settings/workflow/models/shopsphere-inquiry-review";

    private ShopSphereWorkflowSupport() {
    }

    static boolean startWorkflow(final ResourceResolver resolver, final String modelPath,
            final String payloadPath, final Map<String, Object> metadata) {
        if (resolver == null || StringUtils.isBlank(payloadPath)) {
            return false;
        }
        WorkflowSession workflowSession = resolver.adaptTo(WorkflowSession.class);
        if (workflowSession == null) {
            LOG.debug("WorkflowSession unavailable from ResourceResolver; skipping workflow launch for {}", payloadPath);
            return false;
        }
        try {
            WorkflowModel model = resolveModel(workflowSession, modelPath);
            if (model == null) {
                LOG.warn("Workflow model not found at {} or {}", modelPath, FALLBACK_CONF_MODEL);
                return false;
            }
            WorkflowData workflowData = workflowSession.newWorkflowData("JCR_PATH", payloadPath);
            workflowSession.startWorkflow(model, workflowData, metadata);
            LOG.info("Started workflow '{}' for payload {}", model.getId(), payloadPath);
            return true;
        } catch (WorkflowException e) {
            LOG.warn("Unable to start workflow for payload {}: {}", payloadPath, e.getMessage());
            return false;
        }
    }

    private static WorkflowModel resolveModel(final WorkflowSession workflowSession, final String primaryPath) {
        if (StringUtils.isNotBlank(primaryPath)) {
            try {
                WorkflowModel model = workflowSession.getModel(primaryPath);
                if (model != null) {
                    return model;
                }
            } catch (WorkflowException e) {
                LOG.debug("Primary workflow model lookup failed for {}: {}", primaryPath, e.getMessage());
            }
        }
        try {
            return workflowSession.getModel(FALLBACK_CONF_MODEL);
        } catch (WorkflowException e) {
            LOG.debug("Fallback workflow model lookup failed for {}: {}", FALLBACK_CONF_MODEL, e.getMessage());
            return null;
        }
    }
}
