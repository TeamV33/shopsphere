package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.aem.core.services.ProductReviewService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * Exposes customer review retrieval and submission per product SKU.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/reviews")
public class ProductReviewServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient ProductReviewService reviewService;

    @Override
    protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        String sku = StringUtils.trimToEmpty(request.getParameter("sku"));
        if (StringUtils.isBlank(sku)) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("success", false, "message", "Product SKU is required."));
            return;
        }
        Map<String, Object> summary = reviewService.getReviewsForSku(sku);
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, summary);
    }

    @Override
    protected void doPost(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        JsonNode payload;
        try {
            payload = ServletJsonSupport.readPayload(request);
        } catch (IOException e) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_BAD_REQUEST,
                    Map.of("success", false, "message", "Invalid JSON payload."));
            return;
        }

        String sku = ServletJsonSupport.textField(payload, "sku");
        String authorName = ServletJsonSupport.textField(payload, "authorName");
        int rating = payload.has("rating") ? payload.get("rating").asInt(0) : 0;
        String title = ServletJsonSupport.textField(payload, "title");
        String comment = ServletJsonSupport.textField(payload, "comment");

        Map<String, Object> result = reviewService.submitReview(sku, authorName, rating, title, comment);
        boolean ok = Boolean.TRUE.equals(result.get("success"));
        ServletJsonSupport.writeJson(response,
                ok ? HttpServletResponse.SC_OK : HttpServletResponse.SC_BAD_REQUEST, result);
    }
}
