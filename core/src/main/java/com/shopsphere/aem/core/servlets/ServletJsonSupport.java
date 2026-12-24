package com.shopsphere.aem.core.servlets;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;

import javax.servlet.http.Cookie;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Shared JSON request/response and cookie helpers for ShopSphere Sling Servlets.
 */
final class ServletJsonSupport {

    static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private ServletJsonSupport() {
    }

    static void writeJson(final SlingHttpServletResponse response, final int statusCode, final Object payload)
            throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        OBJECT_MAPPER.writeValue(response.getWriter(), payload);
    }

    static JsonNode readPayload(final SlingHttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String raw = sb.toString().trim();
        if (StringUtils.isNotBlank(raw) && (raw.startsWith("{") || raw.startsWith("["))) {
            return OBJECT_MAPPER.readTree(raw);
        }

        ObjectNode node = OBJECT_MAPPER.createObjectNode();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String[] values = entry.getValue();
            if (values != null && values.length > 0) {
                node.put(entry.getKey(), values[0]);
            }
        }
        return node;
    }

    static String textField(final JsonNode node, final String field) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            return "";
        }
        return node.get(field).asText("");
    }

    static String getCookieValue(final SlingHttpServletRequest request, final String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return "";
        }
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return StringUtils.trimToEmpty(cookie.getValue());
            }
        }
        return "";
    }
}
