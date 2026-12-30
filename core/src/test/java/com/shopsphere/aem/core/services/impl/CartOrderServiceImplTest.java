package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.models.dto.CartItemRequest;
import com.shopsphere.aem.core.models.dto.CartSummaryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.CartOrderService;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class CartOrderServiceImplTest {

    private final AemContext context = AppAemContext.newAemContext();
    private CartOrderService cartOrderService;

    @BeforeEach
    void setup() {
        TestResolverHelper.registerDefaultConfig(context);
        context.registerService(ResourceResolverService.class, TestResolverHelper.nonClosingResolverService(context));

        ProductDTO wallet = new ProductDTO();
        wallet.setSku("SS-AC-402");
        wallet.setTitle("Titan Carbon Wallet");
        wallet.setPrice(1000.0);
        wallet.setStock(5);
        wallet.setVariants(Collections.singletonList("Matte Carbon"));

        ProductCatalogService mockCatalog = Mockito.mock(ProductCatalogService.class);
        Mockito.when(mockCatalog.getProductBySku("SS-AC-402")).thenReturn(Optional.of(wallet));
        context.registerService(ProductCatalogService.class, mockCatalog);

        cartOrderService = context.registerInjectActivateService(new CartOrderServiceImpl());
    }

    @Test
    void testCalculateCartWithPromoAndShipping() {
        CartSummaryDTO belowThreshold = cartOrderService.calculateCart(
                Collections.singletonList(new CartItemRequest("SS-AC-402", 1, "Matte Carbon")), "SAVE10");
        assertEquals(1000.0, belowThreshold.getSubtotal());
        assertEquals(100.0, belowThreshold.getDiscountAmount());
        assertEquals(99.0, belowThreshold.getShipping());
        assertEquals(72.0, belowThreshold.getTax());
        assertEquals(1071.0, belowThreshold.getTotal());

        CartSummaryDTO freeShip = cartOrderService.calculateCart(
                Arrays.asList(new CartItemRequest("SS-AC-402", 3, "Matte Carbon")), "WELCOME15");
        assertEquals(3000.0, freeShip.getSubtotal());
        assertEquals(450.0, freeShip.getDiscountAmount());
        assertEquals(0.0, freeShip.getShipping());
        assertEquals(204.0, freeShip.getTax());
        assertEquals(2754.0, freeShip.getTotal());
    }

    @Test
    void testPlaceOrderPersistsToJcr() {
        Map<String, String> shipping = new HashMap<>();
        shipping.put("fullName", "Alex Rivera");
        shipping.put("email", "alex@example.com");
        shipping.put("address", "100 Market St");
        shipping.put("city", "Bengaluru");
        shipping.put("postalCode", "560038");
        shipping.put("paymentMethod", "UPI (GPay / PhonePe)");

        CartOrderService.OrderResult result = cartOrderService.placeOrder(
                Collections.singletonList(new CartItemRequest("SS-AC-402", 10, "Matte Carbon")), "FREESHIP", shipping);

        assertTrue(result.isSuccess());
        assertTrue(result.getOrderId().startsWith("ORD-"));
        assertEquals(5, result.getSummary().getItemCount());

        Resource persisted = context.resourceResolver().getResource("/var/shopsphere/orders/" + result.getOrderId());
        assertEquals("Alex Rivera", persisted.getValueMap().get("customerName", String.class));
        assertEquals("CONFIRMED", persisted.getValueMap().get("status", String.class));
        assertEquals("UPI (GPay / PhonePe)", persisted.getValueMap().get("paymentMethod", String.class));
        assertEquals(1, cartOrderService.getOrdersByEmail("alex@example.com").size());
    }

    @Test
    void testPlaceOrderValidationFailure() {
        CartOrderService.OrderResult missingAddress = cartOrderService.placeOrder(
                Collections.singletonList(new CartItemRequest("SS-AC-402", 1, "")), "", Collections.emptyMap());
        assertFalse(missingAddress.isSuccess());
    }
}
