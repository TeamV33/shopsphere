package com.shopsphere.aem.core.services;

import com.shopsphere.aem.core.models.dto.CartItemRequest;
import com.shopsphere.aem.core.models.dto.CartSummaryDTO;

import java.util.List;
import java.util.Map;

/**
 * Authoritative cart calculation, order history retrieval, and JCR order persistence service.
 */
public interface CartOrderService {

    CartSummaryDTO calculateCart(List<CartItemRequest> items, String promoCode);

    OrderResult placeOrder(List<CartItemRequest> items, String promoCode, Map<String, String> shippingDetails);

    List<Map<String, Object>> getOrdersByEmail(String customerEmail);

    /**
     * Result metadata returned when a storefront order is persisted.
     */
    class OrderResult {
        private final boolean success;
        private final String orderId;
        private final String message;
        private final boolean workflowStarted;
        private final CartSummaryDTO summary;

        public OrderResult(final boolean success, final String orderId, final String message,
                final boolean workflowStarted, final CartSummaryDTO summary) {
            this.success = success;
            this.orderId = orderId;
            this.message = message;
            this.workflowStarted = workflowStarted;
            this.summary = summary;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getOrderId() {
            return orderId;
        }

        public String getMessage() {
            return message;
        }

        public boolean isWorkflowStarted() {
            return workflowStarted;
        }

        public CartSummaryDTO getSummary() {
            return summary;
        }
    }
}
