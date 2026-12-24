package com.shopsphere.aem.core.workflows;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.metadata.SimpleMetaDataMap;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(AemContextExtension.class)
class InquiryReviewWorkflowProcessTest {

    private final AemContext context = AppAemContext.newAemContext();

    @Test
    void testWorkflowProcessRoutesAndMarksReviewed() throws Exception {
        String path = "/var/shopsphere/inquiries/INQ-TEST1";
        context.create().resource(path,
                "jcr:primaryType", "nt:unstructured",
                "recordType", "INQUIRY",
                "subject", "Billing & Refund Request",
                "workflowStatus", "PENDING");

        WorkItem workItem = Mockito.mock(WorkItem.class);
        WorkflowData wfData = Mockito.mock(WorkflowData.class);
        Mockito.when(workItem.getWorkflowData()).thenReturn(wfData);
        Mockito.when(wfData.getPayload()).thenReturn(path);

        WorkflowSession wfSession = Mockito.mock(WorkflowSession.class);
        Mockito.when(wfSession.adaptTo(org.apache.sling.api.resource.ResourceResolver.class))
                .thenReturn(context.resourceResolver());

        InquiryReviewWorkflowProcess process = new InquiryReviewWorkflowProcess();
        process.execute(workItem, wfSession, new SimpleMetaDataMap());

        Resource updated = context.resourceResolver().getResource(path);
        assertEquals("REVIEWED", updated.getValueMap().get("workflowStatus", String.class));
        assertEquals("Priority Support", updated.getValueMap().get("assignedTeam", String.class));
    }
}
