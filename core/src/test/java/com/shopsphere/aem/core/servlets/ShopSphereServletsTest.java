package com.shopsphere.aem.core.servlets;

import com.shopsphere.aem.core.models.dto.CartSummaryDTO;
import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.CartOrderService;
import com.shopsphere.aem.core.services.ContactInquiryService;
import com.shopsphere.aem.core.services.CustomerAuthService;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.services.ProductReviewService;
import com.shopsphere.aem.core.services.WishlistService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

import javax.servlet.http.Cookie;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class ShopSphereServletsTest {

    private final AemContext context = AppAemContext.newAemContext();

    private ProductCatalogService catalogService;
    private CartOrderService cartOrderService;
    private ContactInquiryService contactInquiryService;
    private CustomerAuthService authService;
    private WishlistService wishlistService;
    private ProductReviewService reviewService;

    @BeforeEach
    void setup() {
        catalogService = Mockito.mock(ProductCatalogService.class);
        cartOrderService = Mockito.mock(CartOrderService.class);
        contactInquiryService = Mockito.mock(ContactInquiryService.class);
        authService = Mockito.mock(CustomerAuthService.class);
        wishlistService = Mockito.mock(WishlistService.class);
        reviewService = Mockito.mock(ProductReviewService.class);

        context.registerService(ProductCatalogService.class, catalogService);
        context.registerService(CartOrderService.class, cartOrderService);
        context.registerService(ContactInquiryService.class, contactInquiryService);
        context.registerService(CustomerAuthService.class, authService);
        context.registerService(WishlistService.class, wishlistService);
        context.registerService(ProductReviewService.class, reviewService);
    }

    @Test
    void testProductSearchServletBySku() throws Exception {
        ProductDTO dto = new ProductDTO();
        dto.setSku("SS-EL-101");
        dto.setTitle("AeroSound Pro ANC");
        Mockito.when(catalogService.getProductBySku("SS-EL-101")).thenReturn(Optional.of(dto));
        Mockito.when(catalogService.getRelatedProducts("SS-EL-101", 4)).thenReturn(Collections.emptyList());

        ProductSearchServlet servlet = context.registerInjectActivateService(new ProductSearchServlet());
        context.request().setQueryString("sku=SS-EL-101");
        servlet.doGet(context.request(), context.response());

        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("AeroSound Pro ANC"));
    }

    @Test
    void testCartServletCalculate() throws Exception {
        CartSummaryDTO summary = new CartSummaryDTO();
        summary.setTotal(99.0);
        Mockito.when(cartOrderService.calculateCart(Mockito.anyList(), Mockito.eq("SAVE10"))).thenReturn(summary);

        CartServlet servlet = context.registerInjectActivateService(new CartServlet());
        context.request().setMethod("POST");
        context.request().setContent("{\"action\":\"calculate\",\"promoCode\":\"SAVE10\",\"items\":[{\"sku\":\"SS-EL-101\",\"quantity\":1}]}".getBytes());
        servlet.doPost(context.request(), context.response());

        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("99.0"));
    }

    @Test
    void testContactServletSubmit() throws Exception {
        Mockito.when(contactInquiryService.submitInquiry("Ada", "ada@example.com", "Support", "", "Need help"))
                .thenReturn(new ContactInquiryService.InquiryResult(true, "INQ-999", true, "Received"));

        ContactServlet servlet = context.registerInjectActivateService(new ContactServlet());
        context.request().setMethod("POST");
        context.request().setContent("{\"name\":\"Ada\",\"email\":\"ada@example.com\",\"subject\":\"Support\",\"message\":\"Need help\"}".getBytes());
        servlet.doPost(context.request(), context.response());

        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("INQ-999"));
    }

    @Test
    void testCustomerAuthServletSessionStatus() throws Exception {
        CustomerDTO customer = new CustomerDTO();
        customer.setEmail("ada@example.com");
        customer.setFullName("Ada Lovelace");
        customer.setAuthenticated(true);
        Mockito.when(authService.getCustomerFromToken("tok123")).thenReturn(Optional.of(customer));

        CustomerAuthServlet servlet = context.registerInjectActivateService(new CustomerAuthServlet());
        context.request().addCookie(new Cookie(CustomerAuthServlet.SESSION_COOKIE, "tok123"));
        servlet.doGet(context.request(), context.response());

        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("Ada Lovelace"));
    }

    @Test
    void testOrderHistoryWishlistAndReviewServlets() throws Exception {
        CustomerDTO customer = new CustomerDTO();
        customer.setEmail("ada@example.com");
        customer.setFullName("Ada Lovelace");
        customer.setAuthenticated(true);
        Mockito.when(authService.getCustomerFromToken("tok123")).thenReturn(Optional.of(customer));
        Mockito.when(cartOrderService.getOrdersByEmail("ada@example.com"))
                .thenReturn(Collections.singletonList(Map.of("orderId", "ORD-12345678", "status", "CONFIRMED")));
        Mockito.when(wishlistService.getWishlistSkus("ada@example.com")).thenReturn(Arrays.asList("SS-EL-101"));
        Mockito.when(reviewService.getReviewsForSku("SS-EL-101"))
                .thenReturn(Map.of("sku", "SS-EL-101", "totalReviews", 3));

        OrderHistoryServlet ordersServlet = context.registerInjectActivateService(new OrderHistoryServlet());
        context.request().addCookie(new Cookie(CustomerAuthServlet.SESSION_COOKIE, "tok123"));
        ordersServlet.doGet(context.request(), context.response());
        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("ORD-12345678"));

        WishlistServlet wishlistServlet = context.registerInjectActivateService(new WishlistServlet());
        context.response().reset();
        wishlistServlet.doGet(context.request(), context.response());
        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("SS-EL-101"));

        ProductReviewServlet reviewServlet = context.registerInjectActivateService(new ProductReviewServlet());
        context.response().reset();
        context.request().setQueryString("sku=SS-EL-101");
        reviewServlet.doGet(context.request(), context.response());
        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("SS-EL-101"));
    }
}
