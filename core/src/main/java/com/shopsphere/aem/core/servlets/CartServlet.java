package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.aem.core.models.dto.CartItemRequest;
import com.shopsphere.aem.core.models.dto.CartSummaryDTO;
import com.shopsphere.aem.core.services.CartOrderService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles Shopping Cart recalculations and Order Checkout submissions via Fetch API.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/cart")
public class CartServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient CartOrderService cartOrderService;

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

        String action = StringUtils.defaultIfBlank(ServletJsonSupport.textField(payload, "action"), "calculate");
        String promoCode = ServletJsonSupport.textField(payload, "promoCode");
        List<CartItemRequest> items = parseItems(payload.get("items"));

        if ("checkout".equalsIgnoreCase(action)) {
            Map<String, String> shipping = parseShipping(payload.get("shipping"));
            CartOrderService.OrderResult result = cartOrderService.placeOrder(items, promoCode, shipping);
            Map<String, Object> body = new HashMap<>();
            body.put("success", result.isSuccess());
            body.put("orderId", result.getOrderId());
            body.put("workflowStarted", result.isWorkflowStarted());
            body.put("message", result.getMessage());
            body.put("summary", result.getSummary());
            int status = result.isSuccess() ? HttpServletResponse.SC_OK : HttpServletResponse.SC_BAD_REQUEST;
            ServletJsonSupport.writeJson(response, status, body);
            return;
        }

        CartSummaryDTO summary = cartOrderService.calculateCart(items, promoCode);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("summary", summary);
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
    }

    private List<CartItemRequest> parseItems(final JsonNode itemsNode) {
        List<CartItemRequest> list = new ArrayList<>();
        if (itemsNode != null && itemsNode.isArray()) {
            for (JsonNode item : itemsNode) {
                String sku = ServletJsonSupport.textField(item, "sku");
                int qty = item.has("quantity") ? item.get("quantity").asInt(1) : 1;
                String variant = ServletJsonSupport.textField(item, "variant");
                if (StringUtils.isNotBlank(sku)) {
                    list.add(new CartItemRequest(sku, qty, variant));
                }
            }
        }
        return list;
    }

    private Map<String, String> parseShipping(final JsonNode shippingNode) {
        Map<String, String> map = new HashMap<>();
        if (shippingNode != null && shippingNode.isObject()) {
            map.put("fullName", ServletJsonSupport.textField(shippingNode, "fullName"));
            map.put("email", ServletJsonSupport.textField(shippingNode, "email"));
            map.put("address", ServletJsonSupport.textField(shippingNode, "address"));
            map.put("city", ServletJsonSupport.textField(shippingNode, "city"));
            map.put("postalCode", ServletJsonSupport.textField(shippingNode, "postalCode"));
            map.put("paymentMethod", ServletJsonSupport.textField(shippingNode, "paymentMethod"));
        }
        return map;
    }
}
