package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ProductReviewService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.WishlistService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class WishlistAndReviewServicesTest {

    private final AemContext context = AppAemContext.newAemContext();
    private WishlistService wishlistService;
    private ProductReviewService reviewService;

    @BeforeEach
    void setup() {
        context.registerService(ResourceResolverService.class, TestResolverHelper.nonClosingResolverService(context));
        wishlistService = context.registerInjectActivateService(new WishlistServiceImpl());
        reviewService = context.registerInjectActivateService(new ProductReviewServiceImpl());
    }

    @Test
    void testWishlistToggleAndSync() {
        List<String> added = wishlistService.toggleWishlistSku("user@example.com", "SS-EL-101");
        assertEquals(1, added.size());
        assertTrue(added.contains("SS-EL-101"));

        List<String> synced = wishlistService.syncWishlistSkus("user@example.com", Arrays.asList("SS-SP-502", "SS-EL-101"));
        assertEquals(2, synced.size());
        assertEquals(2, wishlistService.getWishlistSkus("user@example.com").size());

        List<String> toggledOff = wishlistService.toggleWishlistSku("user@example.com", "SS-EL-101");
        assertFalse(toggledOff.contains("SS-EL-101"));
        assertTrue(toggledOff.contains("SS-SP-502"));
    }

    @Test
    void testReviewsSubmitAndAggregate() {
        Map<String, Object> before = reviewService.getReviewsForSku("SS-EL-101");
        assertEquals(3, before.get("totalReviews"));

        Map<String, Object> after = reviewService.submitReview(
                "SS-EL-101", "Vikram Rao", 5, "Awesome ANC", "Super comfortable and clear calls.");
        assertTrue(Boolean.TRUE.equals(after.get("success")));
        assertEquals(4, after.get("totalReviews"));
    }
}
