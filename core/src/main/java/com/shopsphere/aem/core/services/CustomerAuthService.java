package com.shopsphere.aem.core.services;

import com.shopsphere.aem.core.models.dto.CustomerDTO;

import java.util.Optional;

/**
 * Customer account registration, Oak credential authentication, and signed session token service.
 */
public interface CustomerAuthService {

    AuthResult registerCustomer(String fullName, String email, String password, String phone, boolean newsletterOptIn);

    AuthResult authenticateCustomer(String email, String password);

    Optional<CustomerDTO> getCustomerFromToken(String token);

    String createSessionToken(CustomerDTO customer);

    /**
     * Result wrapper for customer registration and login operations.
     */
    class AuthResult {
        private final boolean success;
        private final String message;
        private final CustomerDTO customer;
        private final String sessionToken;

        public AuthResult(final boolean success, final String message,
                final CustomerDTO customer, final String sessionToken) {
            this.success = success;
            this.message = message;
            this.customer = customer;
            this.sessionToken = sessionToken;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public CustomerDTO getCustomer() {
            return customer;
        }

        public String getSessionToken() {
            return sessionToken;
        }
    }
}
