package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.services.CustomerAuthService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class CustomerAuthServiceImplTest {

    private final AemContext context = AppAemContext.newAemContext();
    private CustomerAuthService authService;

    @BeforeEach
    void setup() {
        TestResolverHelper.registerDefaultConfig(context);
        context.registerService(ResourceResolverService.class, TestResolverHelper.nonClosingResolverService(context));
        authService = context.registerInjectActivateService(new CustomerAuthServiceImpl());
    }

    @Test
    void testCreateAndValidateSessionToken() {
        CustomerDTO customer = new CustomerDTO();
        customer.setUserId("ss_12345");
        customer.setEmail("vishnu@shopsphere.com");
        customer.setFullName("Vishnu Reddy");

        String token = authService.createSessionToken(customer);
        Optional<CustomerDTO> parsed = authService.getCustomerFromToken(token);
        assertTrue(parsed.isPresent());
        assertEquals("vishnu@shopsphere.com", parsed.get().getEmail());
        assertEquals("Vishnu Reddy", parsed.get().getFullName());

        assertFalse(authService.getCustomerFromToken(token + "tampered").isPresent());
        assertFalse(authService.getCustomerFromToken("invalid").isPresent());
    }

    @Test
    void testValidationErrorsOnShortPasswordAndBadEmail() {
        CustomerAuthService.AuthResult badEmail = authService.registerCustomer("Test User", "bad", "secret123", "", true);
        assertFalse(badEmail.isSuccess());

        CustomerAuthService.AuthResult shortPwd = authService.registerCustomer("Test User", "test@example.com", "123", "", false);
        assertFalse(shortPwd.isSuccess());
    }
}
