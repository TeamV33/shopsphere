package com.shopsphere.aem.core.servlets;

import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * RESTful JSON endpoint serving ShopSphere product catalog, search, filtering, and category data.
 */
@Component(service = Servlet.class)
@SlingServletPaths("/bin/shopsphere/products")
public class ProductSearchServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;

    @Reference
    private transient ProductCatalogService productCatalogService;

    @Override
    protected void doGet(final SlingHttpServletRequest request, final SlingHttpServletResponse response)
            throws IOException {
        String sku = StringUtils.trimToEmpty(request.getParameter("sku"));
        if (StringUtils.isNotBlank(sku)) {
            Optional<ProductDTO> product = productCatalogService.getProductBySku(sku);
            Map<String, Object> body = new HashMap<>();
            body.put("found", product.isPresent());
            if (product.isPresent()) {
                body.put("product", product.get());
                body.put("relatedProducts", productCatalogService.getRelatedProducts(sku, 4));
                ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
            } else {
                body.put("message", "Product not found for SKU " + sku);
                ServletJsonSupport.writeJson(response, HttpServletResponse.SC_NOT_FOUND, body);
            }
            return;
        }

        boolean featuredOnly = Boolean.parseBoolean(request.getParameter("featured"));
        List<CategoryDTO> categories = productCatalogService.getAllCategories();
        List<ProductDTO> products;

        if (featuredOnly) {
            int limit = parseIntParam(request.getParameter("limit"), 8);
            products = productCatalogService.getFeaturedProducts(limit);
        } else {
            String query = request.getParameter("q");
            String category = request.getParameter("category");
            String sortBy = request.getParameter(HttpConstants.METHOD_GET.equals("GET") ? "sort" : "sort");
            Double minPrice = parseDoubleParam(request.getParameter("minPrice"));
            Double maxPrice = parseDoubleParam(request.getParameter("maxPrice"));
            products = productCatalogService.searchProducts(query, category, sortBy, minPrice, maxPrice);
        }

        Map<String, Object> body = new HashMap<>();
        body.put("total", products.size());
        body.put("products", products);
        body.put("categories", categories);
        ServletJsonSupport.writeJson(response, HttpServletResponse.SC_OK, body);
    }

    private Double parseDoubleParam(final String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            return Double.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseIntParam(final String raw, final int defaultVal) {
        if (StringUtils.isBlank(raw)) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
