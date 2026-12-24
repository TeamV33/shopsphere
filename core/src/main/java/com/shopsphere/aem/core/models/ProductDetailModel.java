package com.shopsphere.aem.core.models;

import com.adobe.cq.export.json.ExporterConstants;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Exporter;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Sling Model powering the Product Details Page (PDP), resolving products via query parameter,
 * Sling selector, or authored default SKU fallback.
 */
@Model(
    adaptables = { SlingHttpServletRequest.class, Resource.class },
    resourceType = ProductDetailModel.RESOURCE_TYPE,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(name = ExporterConstants.SLING_MODEL_EXPORTER_NAME, extensions = ExporterConstants.SLING_MODEL_EXTENSION)
public class ProductDetailModel {

    public static final String RESOURCE_TYPE = "shopsphere/components/product-detail";

    @ValueMapValue
    @Default(values = "SS-EL-101")
    private String defaultSku;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PRODUCTS_PATH)
    private String plpPath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.PDP_PATH)
    private String pdpBasePath;

    @ValueMapValue
    @Default(values = ShopSphereConstants.CART_PATH)
    private String cartPath;

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private ProductCatalogService productCatalogService;

    private ProductDTO product;
    private List<ProductDTO> relatedProducts = Collections.emptyList();
    private String requestedSku;

    @PostConstruct
    protected void init() {
        requestedSku = resolveRequestedSku();
        if (productCatalogService == null) {
            return;
        }
        Optional<ProductDTO> match = productCatalogService.getProductBySku(requestedSku);
        if (!match.isPresent() && StringUtils.isNotBlank(defaultSku)) {
            match = productCatalogService.getProductBySku(defaultSku);
        }
        if (match.isPresent()) {
            product = match.get();
            relatedProducts = productCatalogService.getRelatedProducts(product.getSku(), 4);
        }
    }

    private String resolveRequestedSku() {
        String paramSku = ShopSphereConstants.getQueryParam(request, "sku", "");
        if (StringUtils.isNotBlank(paramSku)) {
            return paramSku;
        }
        if (request != null && request.getRequestPathInfo() != null) {
            String[] selectors = request.getRequestPathInfo().getSelectors();
            if (selectors != null && selectors.length > 0 && StringUtils.isNotBlank(selectors[0])) {
                return selectors[0];
            }
        }
        return defaultSku;
    }

    public boolean isFound() {
        return product != null;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public List<ProductDTO> getRelatedProducts() {
        return Collections.unmodifiableList(relatedProducts);
    }

    public String getRequestedSku() {
        return requestedSku;
    }

    public String getPlpPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(plpPath, ShopSphereConstants.PRODUCTS_PATH);
    }

    public String getPdpBasePath() {
        return ShopSphereConstants.appendHtmlIfNeeded(pdpBasePath, ShopSphereConstants.PDP_PATH);
    }

    public String getCartPath() {
        return ShopSphereConstants.appendHtmlIfNeeded(cartPath, ShopSphereConstants.CART_PATH);
    }
}
