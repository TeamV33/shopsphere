package com.shopsphere.aem.core.servlets;

import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.services.CartOrderService;
import com.shopsphere.aem.core.services.CustomerAuthService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Returns authenticated customer order history from /var/shopsphere/orders.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/orders")
public class OrderHistoryServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient CustomerAuthService customerAuthService;

    @Reference
    private transient CartOrderService cartOrderService;

    @Override
    protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        String token = ServletJsonSupport.getCookieValue(request, CustomerAuthServlet.SESSION_COOKIE);
        Optional<CustomerDTO> customer = customerAuthService.getCustomerFromToken(token);
        if (!customer.isPresent()) {
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    Map.of("authenticated", false, "orders", Collections.emptyList(),
                            "message", "Sign in to view your order history."));
            return;
        }

        List<Map<String, Object>> orders = cartOrderService.getOrdersByEmail(customer.get().getEmail());
        Map<String, Object> body = new HashMap<>();
        body.put("authenticated", true);
        body.put("orders", orders);
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
    }
}
