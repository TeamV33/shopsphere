package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.aem.core.services.ContactInquiryService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles Contact Us form submissions, persisting inquiries to JCR and initiating AEM Workflow.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/contact")
public class ContactServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient ContactInquiryService contactInquiryService;

    @Override
    protected void doPost(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        JsonNode payload;
        try {
            payload = ServletJsonSupport.readPayload(request);
        } catch (IOException e) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("success", false, "message", "Invalid request format."));
            return;
        }

        String name = ServletJsonSupport.textField(payload, "name");
        String email = ServletJsonSupport.textField(payload, "email");
        String subject = ServletJsonSupport.textField(payload, "subject");
        String orderNumber = ServletJsonSupport.textField(payload, "orderNumber");
        String message = ServletJsonSupport.textField(payload, "message");

        ContactInquiryService.InquiryResult result = contactInquiryService.submitInquiry(
                name, email, subject, orderNumber, message);

        Map<String, Object> body = new HashMap<>();
        body.put("success", result.isSuccess());
        body.put("inquiryId", result.getInquiryId());
        body.put("workflowStarted", result.isWorkflowStarted());
        body.put("message", result.getMessage());

        int status = result.isSuccess() ? HttpServletResponse.SC_OK : HttpServletResponse.SC_BAD_REQUEST;
        ServletJsonSupport.writeJson(response, status, body);
    }
}
