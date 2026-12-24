package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.services.CustomerAuthService;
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
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Handles ShopSphere customer registration, login, session status lookup, and logout.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/auth")
public class CustomerAuthServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    static final String SESSION_COOKIE = "shopsphere_session";
    private static final int COOKIE_MAX_AGE = 7 * 24 * 60 * 60;

    @Reference
    private transient CustomerAuthService customerAuthService;

    @Override
    protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        String token = ServletJsonSupport.getCookieValue(request, SESSION_COOKIE);
        Optional<CustomerDTO> customer = customerAuthService.getCustomerFromToken(token);

        Map<String, Object> body = new HashMap<>();
        body.put("authenticated", customer.isPresent());
        customer.ifPresent(c -> body.put("customer", c));
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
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

        String action = StringUtils.defaultIfBlank(ServletJsonSupport.textField(payload, "action"), "login");
        if ("logout".equalsIgnoreCase(action)) {
            clearSessionCookie(response);
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK,
                    Map.of("success", true, "message", "Signed out successfully."));
            return;
        }

        CustomerAuthService.AuthResult result;
        if ("register".equalsIgnoreCase(action)) {
            String fullName = ServletJsonSupport.textField(payload, "fullName");
            String email = ServletJsonSupport.textField(payload, "email");
            String password = ServletJsonSupport.textField(payload, "password");
            String phone = ServletJsonSupport.textField(payload, "phone");
            boolean newsletterOptIn = payload.has("newsletterOptIn") && payload.get("newsletterOptIn").asBoolean(false);
            result = customerAuthService.registerCustomer(fullName, email, password, phone, newsletterOptIn);
        } else {
            String email = ServletJsonSupport.textField(payload, "email");
            String password = ServletJsonSupport.textField(payload, "password");
            result = customerAuthService.authenticateCustomer(email, password);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("success", result.isSuccess());
        body.put("message", result.getMessage());
        if (result.isSuccess() && result.getCustomer() != null) {
            setSessionCookie(response, result.getSessionToken());
            body.put("customer", result.getCustomer());
            ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
        } else {
            int code = "login".equalsIgnoreCase(action)
                    ? HttpServletResponse.SC_UNAUTHORIZED
                    : HttpServletResponse.SC_BAD_REQUEST;
            ServletJsonSupport.writeJson(response, code, body);
        }
    }

    private void setSessionCookie(final SlingHttpServletResponse response, final String token) {
        response.addHeader("Set-Cookie",
                SESSION_COOKIE + "=" + token + "; Path=/; Max-Age=" + COOKIE_MAX_AGE + "; HttpOnly; SameSite=Lax");
    }

    private void clearSessionCookie(final SlingHttpServletResponse response) {
        response.addHeader("Set-Cookie",
                SESSION_COOKIE + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
    }
}
