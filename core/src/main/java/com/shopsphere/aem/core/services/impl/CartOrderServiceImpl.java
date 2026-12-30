package com.shopsphere.aem.core.services.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.shopsphere.aem.core.models.dto.CartItemDTO;
import com.shopsphere.aem.core.models.dto.CartItemRequest;
import com.shopsphere.aem.core.models.dto.CartSummaryDTO;
import com.shopsphere.aem.core.models.dto.CurrencyUtils;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.CartOrderService;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceUtil;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Validates shopping cart pricing against catalog Content Fragments, evaluates promos,
 * and persists checkout orders under /var/shopsphere/orders.
 */
@Component(service = CartOrderService.class)
public class CartOrderServiceImpl implements CartOrderService {

    private static final Logger LOG = LoggerFactory.getLogger(CartOrderServiceImpl.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Reference
    private ProductCatalogService productCatalogService;

    @Reference
    private ShopSphereConfigService configService;

    @Reference
    private ResourceResolverService resourceResolverService;

    @Override
    public CartSummaryDTO calculateCart(final List<CartItemRequest> items, final String promoCode) {
        Map<String, CartItemRequest> mergedRequests = mergeItemRequests(items);
        List<CartItemDTO> validatedItems = new ArrayList<>();

        double subtotal = 0.0;
        int itemCount = 0;

        for (CartItemRequest req : mergedRequests.values()) {
            Optional<ProductDTO> productOpt = productCatalogService.getProductBySku(req.getSku());
            if (!productOpt.isPresent()) {
                continue;
            }
            ProductDTO product = productOpt.get();
            int maxStock = Math.max(0, product.getStock());
            int requestedQty = Math.max(1, req.getQuantity());
            int effectiveQty = maxStock > 0 ? Math.min(requestedQty, maxStock) : 0;
            if (effectiveQty <= 0) {
                continue;
            }

            double lineTotal = roundCurrency(product.getPrice() * effectiveQty);
            CartItemDTO itemDto = new CartItemDTO();
            itemDto.setSku(product.getSku());
            itemDto.setTitle(product.getTitle());
            itemDto.setPrice(product.getPrice());
            itemDto.setQuantity(effectiveQty);
            itemDto.setVariant(StringUtils.defaultIfBlank(req.getVariant(),
                    product.getVariants().isEmpty() ? "Standard" : product.getVariants().get(0)));
            itemDto.setLineTotal(lineTotal);
            itemDto.setImagePath(product.getImagePath());
            itemDto.setInStock(true);
            itemDto.setMaxStock(maxStock);

            validatedItems.add(itemDto);
            subtotal = roundCurrency(subtotal + lineTotal);
            itemCount += effectiveQty;
        }

        String normalizedPromo = StringUtils.trimToEmpty(promoCode).toUpperCase(Locale.ROOT);
        double discountAmount = 0.0;
        boolean freeShipPromo = false;
        String promoMessage = "";

        if ("WELCOME15".equals(normalizedPromo) && subtotal > 0) {
            discountAmount = roundCurrency(subtotal * 0.15);
            promoMessage = "Promo WELCOME15 applied (15% off).";
        } else if ("SAVE10".equals(normalizedPromo) && subtotal > 0) {
            discountAmount = roundCurrency(subtotal * 0.10);
            promoMessage = "Promo SAVE10 applied (10% off).";
        } else if ("FREESHIP".equals(normalizedPromo) && subtotal > 0) {
            freeShipPromo = true;
            promoMessage = "Promo FREESHIP applied (Free standard shipping).";
        } else if (StringUtils.isNotBlank(normalizedPromo)) {
            promoMessage = "Code '" + normalizedPromo + "' is not active. Try WELCOME15, SAVE10, or FREESHIP.";
        }

        double discountedSubtotal = Math.max(0.0, roundCurrency(subtotal - discountAmount));
        double freeShippingThreshold = configService.getFreeShippingThreshold();
        double shipping = 0.0;
        if (discountedSubtotal > 0 && !freeShipPromo && discountedSubtotal < freeShippingThreshold) {
            shipping = roundCurrency(configService.getFlatShippingRate());
        }
        double freeShippingRemaining = discountedSubtotal >= freeShippingThreshold || freeShipPromo
                ? 0.0
                : roundCurrency(freeShippingThreshold - discountedSubtotal);

        double tax = roundCurrency(discountedSubtotal * configService.getTaxRate());
        double total = roundCurrency(discountedSubtotal + shipping + tax);

        CartSummaryDTO summary = new CartSummaryDTO();
        summary.setItems(validatedItems);
        summary.setItemCount(itemCount);
        summary.setSubtotal(subtotal);
        summary.setDiscountCode(normalizedPromo);
        summary.setDiscountAmount(discountAmount);
        summary.setShipping(shipping);
        summary.setTax(tax);
        summary.setTotal(total);
        summary.setFreeShippingRemaining(freeShippingRemaining);
        summary.setPromoMessage(promoMessage);
        return summary;
    }

    @Override
    public OrderResult placeOrder(final List<CartItemRequest> items, final String promoCode,
            final Map<String, String> shippingDetails) {
        CartSummaryDTO summary = calculateCart(items, promoCode);
        if (summary.getItems().isEmpty()) {
            return new OrderResult(false, "", "Your cart has no valid in-stock items.", false, summary);
        }

        String fullName = StringUtils.trimToEmpty(shippingDetails.get("fullName"));
        String email = StringUtils.trimToEmpty(shippingDetails.get("email"));
        String address = StringUtils.trimToEmpty(shippingDetails.get("address"));
        if (StringUtils.isBlank(fullName) || StringUtils.isBlank(email) || StringUtils.isBlank(address)) {
            return new OrderResult(false, "", "Please provide your full name, email, and shipping address.", false, summary);
        }

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource ordersRoot = ResourceUtil.getOrCreateResource(
                    resolver, configService.getOrdersRootPath(),
                    Collections.singletonMap("jcr:primaryType", "sling:Folder"),
                    "sling:Folder", true);

            Map<String, Object> props = new HashMap<>();
            props.put("jcr:primaryType", "nt:unstructured");
            props.put("orderId", orderId);
            props.put("recordType", "ORDER");
            props.put("customerName", fullName);
            props.put("customerEmail", email);
            props.put("shippingAddress", address);
            props.put("city", StringUtils.trimToEmpty(shippingDetails.get("city")));
            props.put("postalCode", StringUtils.trimToEmpty(shippingDetails.get("postalCode")));
            props.put("paymentMethod", StringUtils.defaultIfBlank(shippingDetails.get("paymentMethod"), "UPI"));
            props.put("promoCode", summary.getDiscountCode());
            props.put("itemCount", summary.getItemCount());
            props.put("subtotal", summary.getSubtotal());
            props.put("discountAmount", summary.getDiscountAmount());
            props.put("shipping", summary.getShipping());
            props.put("tax", summary.getTax());
            props.put("total", summary.getTotal());
            props.put("status", "CONFIRMED");
            props.put("workflowStatus", "PENDING");
            props.put("createdAt", Calendar.getInstance());
            props.put("itemsJson", serializeItems(summary.getItems()));

            Resource orderNode = resolver.create(ordersRoot, orderId, props);
            resolver.commit();

            Map<String, Object> wfMeta = new HashMap<>();
            wfMeta.put("workflowTitle", "ShopSphere Order " + orderId);
            wfMeta.put("recordType", "ORDER");
            boolean wfStarted = ShopSphereWorkflowSupport.startWorkflow(
                    resolver, configService.getInquiryWorkflowModelPath(), orderNode.getPath(), wfMeta);

            LOG.info("Order {} persisted for {} ({} items, total {})",
                    orderId, email, summary.getItemCount(), summary.getFormattedTotal());
            return new OrderResult(true, orderId, "Order placed successfully.", wfStarted, summary);
        } catch (LoginException | PersistenceException e) {
            LOG.error("Failed to persist order {}", orderId, e);
            return new OrderResult(false, "", "Unable to place order right now. Please try again.", false, summary);
        }
    }

    @Override
    public List<Map<String, Object>> getOrdersByEmail(final String customerEmail) {
        String targetEmail = StringUtils.trimToEmpty(customerEmail).toLowerCase(Locale.ROOT);
        if (StringUtils.isBlank(targetEmail)) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> orders = new ArrayList<>();
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource ordersRoot = resolver.getResource(configService.getOrdersRootPath());
            if (ordersRoot == null) {
                return Collections.emptyList();
            }
            for (Resource child : ordersRoot.getChildren()) {
                ValueMap vm = child.getValueMap();
                String orderEmail = StringUtils.trimToEmpty(vm.get("customerEmail", "")).toLowerCase(Locale.ROOT);
                if (!targetEmail.equals(orderEmail)) {
                    continue;
                }
                Map<String, Object> record = new LinkedHashMap<>();
                double total = vm.get("total", 0.0);
                Calendar createdCal = vm.get("createdAt", Calendar.class);
                String createdIso = createdCal != null
                        ? createdCal.toInstant().toString()
                        : Instant.now().toString();
                record.put("orderId", vm.get("orderId", child.getName()));
                record.put("customerName", vm.get("customerName", ""));
                record.put("customerEmail", vm.get("customerEmail", ""));
                record.put("city", vm.get("city", ""));
                record.put("postalCode", vm.get("postalCode", ""));
                record.put("paymentMethod", vm.get("paymentMethod", "UPI"));
                record.put("promoCode", vm.get("promoCode", ""));
                record.put("itemCount", vm.get("itemCount", 0));
                record.put("total", total);
                record.put("formattedTotal", CurrencyUtils.formatInr(total));
                record.put("status", vm.get("status", "CONFIRMED"));
                record.put("workflowStatus", vm.get("workflowStatus", "PENDING"));
                record.put("createdAt", createdIso);
                record.put("items", parseItemsJson(vm.get("itemsJson", "[]")));
                orders.add(record);
            }
            orders.sort((a, b) -> String.valueOf(b.get("createdAt")).compareTo(String.valueOf(a.get("createdAt"))));
        } catch (LoginException e) {
            LOG.error("Unable to query order history for {}", targetEmail, e);
        }
        return orders;
    }

    private List<Map<String, Object>> parseItemsJson(final String json) {
        if (StringUtils.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<Map<String, Object>>>() { });
        } catch (IOException e) {
            LOG.warn("Unable to parse persisted order itemsJson", e);
            return Collections.emptyList();
        }
    }

    private Map<String, CartItemRequest> mergeItemRequests(final List<CartItemRequest> items) {
        if (items == null) {
            return Collections.emptyMap();
        }
        Map<String, CartItemRequest> merged = new LinkedHashMap<>();
        for (CartItemRequest req : items) {
            if (req == null || StringUtils.isBlank(req.getSku())) {
                continue;
            }
            String sku = req.getSku().trim().toUpperCase(Locale.ROOT);
            String variant = StringUtils.trimToEmpty(req.getVariant());
            String key = sku + "::" + variant.toLowerCase(Locale.ROOT);
            int qty = Math.max(1, req.getQuantity());
            if (merged.containsKey(key)) {
                CartItemRequest existing = merged.get(key);
                existing.setQuantity(existing.getQuantity() + qty);
            } else {
                merged.put(key, new CartItemRequest(sku, qty, variant));
            }
        }
        return merged;
    }

    private String serializeItems(final List<CartItemDTO> items) {
        try {
            return OBJECT_MAPPER.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            LOG.warn("Unable to serialize order line items", e);
            return "[]";
        }
    }

    private double roundCurrency(final double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
