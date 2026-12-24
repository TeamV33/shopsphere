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
        wallet.setPrice(50.00);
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
        assertEquals(50.0, belowThreshold.getSubtotal());
        assertEquals(5.0, belowThreshold.getDiscountAmount());
        assertEquals(7.99, belowThreshold.getShipping());
        assertEquals(3.6, belowThreshold.getTax());
        assertEquals(56.59, belowThreshold.getTotal());

        CartSummaryDTO freeShip = cartOrderService.calculateCart(
                Arrays.asList(new CartItemRequest("SS-AC-402", 2, "Matte Carbon")), "WELCOME15");
        assertEquals(100.0, freeShip.getSubtotal());
        assertEquals(15.0, freeShip.getDiscountAmount());
        assertEquals(0.0, freeShip.getShipping());
        assertEquals(6.8, freeShip.getTax());
        assertEquals(91.8, freeShip.getTotal());
    }

    @Test
    void testPlaceOrderPersistsToJcr() {
        Map<String, String> shipping = new HashMap<>();
        shipping.put("fullName", "Alex Rivera");
        shipping.put("email", "alex@example.com");
        shipping.put("address", "100 Market St");
        shipping.put("city", "San Jose");
        shipping.put("postalCode", "95110");

        CartOrderService.OrderResult result = cartOrderService.placeOrder(
                Collections.singletonList(new CartItemRequest("SS-AC-402", 10, "Matte Carbon")), "FREESHIP", shipping);

        assertTrue(result.isSuccess());
        assertTrue(result.getOrderId().startsWith("ORD-"));
        assertEquals(5, result.getSummary().getItemCount());

        Resource persisted = context.resourceResolver().getResource("/var/shopsphere/orders/" + result.getOrderId());
        assertEquals("Alex Rivera", persisted.getValueMap().get("customerName", String.class));
        assertEquals("CONFIRMED", persisted.getValueMap().get("status", String.class));
    }

    @Test
    void testPlaceOrderValidationFailure() {
        CartOrderService.OrderResult missingAddress = cartOrderService.placeOrder(
                Collections.singletonList(new CartItemRequest("SS-AC-402", 1, "")), "", Collections.emptyMap());
        assertFalse(missingAddress.isSuccess());
    }
}
