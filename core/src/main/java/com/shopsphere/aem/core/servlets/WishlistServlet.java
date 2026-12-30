package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.services.CustomerAuthService;
import com.shopsphere.aem.core.services.WishlistService;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles customer Wishlist fetch, toggle, and merge requests.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/wishlist")
public class WishlistServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient CustomerAuthService customerAuthService;

    @Reference
    private transient WishlistService wishlistService;

    @Override
    protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        Optional<CustomerDTO> customer = resolveCustomer(request);
        if (!customer.isPresent()) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("authenticated", false, "skus", Collections.emptyList()));
            return;
        }
        List<String> skus = wishlistService.getWishlistSkus(customer.get().getEmail());
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK,
                Map.of("authenticated", true, "skus", skus));
    }

    @Override
    protected void doPost(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        Optional<CustomerDTO> customer = resolveCustomer(request);
        if (!customer.isPresent()) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("success", false, "authenticated", false, "message", "Sign in to sync wishlist."));
            return;
        }

        JsonNode payload = ServletJsonSupport.readPayload(request);
        String action = StringUtils.defaultIfBlank(ServletJsonSupport.textField(payload, "action"), "toggle");
        List<String> updated;

        if ("sync".equalsIgnoreCase(action)) {
            List<String> incoming = new ArrayList<>();
            JsonNode arr = payload.get("skus");
            if (arr != null && arr.isArray()) {
                for (JsonNode n : arr) {
                    if (n.isTextual()) {
                        incoming.add(n.asText());
                    }
                }
            }
            updated = wishlistService.syncWishlistSkus(customer.get().getEmail(), incoming);
        } else {
            String sku = ServletJsonSupport.textField(payload, "sku");
            updated = wishlistService.toggleWishlistSku(customer.get().getEmail(), sku);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("authenticated", true);
        body.put("skus", updated);
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
    }

    private Optional<CustomerDTO> resolveCustomer(final SlingHttpServletRequest request) {
        String token = ServletJsonSupport.getCookieValue(request, CustomerAuthServlet.SESSION_COOKIE);
        return customerAuthService.getCustomerFromToken(token);
    }
}
