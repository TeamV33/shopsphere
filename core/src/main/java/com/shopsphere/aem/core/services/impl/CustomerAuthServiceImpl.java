package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.models.dto.CustomerDTO;
import com.shopsphere.aem.core.services.CustomerAuthService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.jackrabbit.api.security.user.Authorizable;
import org.apache.jackrabbit.api.security.user.Group;
import org.apache.jackrabbit.api.security.user.User;
import org.apache.jackrabbit.api.security.user.UserManager;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.jcr.api.SlingRepository;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.SimpleCredentials;
import javax.jcr.Value;
import javax.jcr.ValueFactory;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Manages ShopSphere customer accounts in JCR via Jackrabbit UserManager and verifies
 * credentials against Oak using SlingRepository with HMAC-SHA256 signed session tokens.
 */
@Component(service = CustomerAuthService.class)
public class CustomerAuthServiceImpl implements CustomerAuthService {

    private static final Logger LOG = LoggerFactory.getLogger(CustomerAuthServiceImpl.class);
    private static final String CUSTOMERS_PATH = "/home/users/shopsphere";
    private static final String CUSTOMERS_GROUP = "shopsphere-customers";
    private static final long TOKEN_TTL_MS = 7L * 24 * 60 * 60 * 1000;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Reference
    private ResourceResolverService resourceResolverService;

    @Reference
    private ShopSphereConfigService configService;

    @Reference(cardinality = ReferenceCardinality.OPTIONAL)
    private SlingRepository slingRepository;

    @Override
    public AuthResult registerCustomer(final String fullName, final String email, final String password,
            final String phone, final boolean newsletterOptIn) {
        String cleanName = StringUtils.trimToEmpty(fullName);
        String cleanEmail = StringUtils.trimToEmpty(email).toLowerCase(Locale.ROOT);
        String cleanPhone = StringUtils.trimToEmpty(phone);

        if (StringUtils.isBlank(cleanName) || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return new AuthResult(false, "Please provide a valid full name and email address.", null, "");
        }
        if (StringUtils.isBlank(password) || password.length() < 6) {
            return new AuthResult(false, "Password must be at least 6 characters.", null, "");
        }

        String userId = buildCustomerUserId(cleanEmail);
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            UserManager userManager = resolver.adaptTo(UserManager.class);
            Session session = resolver.adaptTo(Session.class);
            if (userManager == null || session == null) {
                return new AuthResult(false, "User management service unavailable.", null, "");
            }

            if (findUserByEmailOrId(userManager, cleanEmail, userId) != null) {
                return new AuthResult(false, "An account with this email already exists.", null, "");
            }

            User user = userManager.createUser(userId, password, () -> userId, CUSTOMERS_PATH);
            ValueFactory vf = session.getValueFactory();
            user.setProperty("profile/givenName", vf.createValue(cleanName));
            user.setProperty("profile/email", vf.createValue(cleanEmail));
            user.setProperty("profile/phone", vf.createValue(cleanPhone));
            user.setProperty("profile/newsletterOptIn", vf.createValue(newsletterOptIn));
            user.setProperty("profile/createdAt", vf.createValue(Instant.now().toString()));

            Authorizable groupAuth = userManager.getAuthorizable(CUSTOMERS_GROUP);
            if (groupAuth instanceof Group) {
                ((Group) groupAuth).addMember(user);
            }

            resolver.commit();

            CustomerDTO dto = toCustomerDto(user);
            String token = createSessionToken(dto);
            LOG.info("Registered ShopSphere customer {} ({})", cleanEmail, userId);
            return new AuthResult(true, "Account created successfully.", dto, token);
        } catch (LoginException | RepositoryException | PersistenceException e) {
            LOG.error("Failed to register customer {}", cleanEmail, e);
            return new AuthResult(false, "Unable to complete registration. Please try again.", null, "");
        }
    }

    @Override
    public AuthResult authenticateCustomer(final String email, final String password) {
        String cleanEmail = StringUtils.trimToEmpty(email).toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches() || StringUtils.isBlank(password)) {
            return new AuthResult(false, "Please enter your email and password.", null, "");
        }

        String candidateId = buildCustomerUserId(cleanEmail);
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            UserManager userManager = resolver.adaptTo(UserManager.class);
            if (userManager == null) {
                return new AuthResult(false, "Authentication service unavailable.", null, "");
            }
            User user = findUserByEmailOrId(userManager, cleanEmail, candidateId);
            if (user == null || user.isDisabled()) {
                return new AuthResult(false, "Invalid email or password.", null, "");
            }
            if (!verifyCredentials(user.getID(), password)) {
                return new AuthResult(false, "Invalid email or password.", null, "");
            }

            CustomerDTO dto = toCustomerDto(user);
            String token = createSessionToken(dto);
            LOG.info("Customer {} signed in", cleanEmail);
            return new AuthResult(true, "Signed in successfully.", dto, token);
        } catch (LoginException | RepositoryException e) {
            LOG.error("Error authenticating customer {}", cleanEmail, e);
            return new AuthResult(false, "Authentication failed.", null, "");
        }
    }

    @Override
    public Optional<CustomerDTO> getCustomerFromToken(final String token) {
        if (StringUtils.isBlank(token) || !token.contains(".")) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.", 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        try {
            String payloadB64 = parts[0];
            String providedSig = parts[1];
            String expectedSig = signPayload(payloadB64);
            if (!MessageDigest.isEqual(
                    expectedSig.getBytes(StandardCharsets.UTF_8),
                    providedSig.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            String decoded = new String(Base64.getUrlDecoder().decode(payloadB64), StandardCharsets.UTF_8);
            String[] fields = decoded.split("\\|", 4);
            if (fields.length < 4) {
                return Optional.empty();
            }
            long expiry = Long.parseLong(fields[3]);
            if (System.currentTimeMillis() > expiry) {
                return Optional.empty();
            }

            CustomerDTO dto = new CustomerDTO();
            dto.setUserId(fields[0]);
            dto.setEmail(fields[1]);
            dto.setFullName(fields[2]);
            dto.setAuthenticated(true);

            try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
                UserManager userManager = resolver.adaptTo(UserManager.class);
                if (userManager != null) {
                    Authorizable auth = userManager.getAuthorizable(fields[0]);
                    if (auth instanceof User && !((User) auth).isDisabled()) {
                        return Optional.of(toCustomerDto((User) auth));
                    }
                }
            } catch (LoginException | RepositoryException e) {
                LOG.debug("Using token claims for customer {}: {}", fields[0], e.getMessage());
            }
            return Optional.of(dto);
        } catch (IllegalArgumentException e) {
            LOG.debug("Invalid customer session token format");
            return Optional.empty();
        }
    }

    @Override
    public String createSessionToken(final CustomerDTO customer) {
        if (customer == null) {
            return "";
        }
        long expiry = System.currentTimeMillis() + TOKEN_TTL_MS;
        String safeName = StringUtils.defaultString(customer.getFullName(), "Customer").replace("|", " ");
        String rawPayload = String.join("|",
                StringUtils.defaultString(customer.getUserId()),
                StringUtils.defaultString(customer.getEmail()),
                safeName,
                String.valueOf(expiry));
        String payloadB64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(rawPayload.getBytes(StandardCharsets.UTF_8));
        String sig = signPayload(payloadB64);
        return payloadB64 + "." + sig;
    }

    protected boolean verifyCredentials(final String userId, final String password) {
        if (slingRepository == null) {
            LOG.warn("SlingRepository unavailable; cannot verify Oak credentials for {}", userId);
            return false;
        }
        Session authSession = null;
        try {
            authSession = slingRepository.login(new SimpleCredentials(userId, password.toCharArray()));
            return authSession != null;
        } catch (javax.jcr.LoginException e) {
            return false;
        } catch (RepositoryException e) {
            LOG.warn("Repository error during login check for {}", userId, e);
            return false;
        } finally {
            if (authSession != null && authSession.isLive()) {
                authSession.logout();
            }
        }
    }

    private User findUserByEmailOrId(final UserManager userManager, final String email, final String fallbackId)
            throws RepositoryException {
        Authorizable byId = userManager.getAuthorizable(fallbackId);
        if (byId instanceof User) {
            return (User) byId;
        }
        Iterator<Authorizable> found = userManager.findAuthorizables("profile/email", email, UserManager.SEARCH_TYPE_USER);
        while (found.hasNext()) {
            Authorizable next = found.next();
            if (next instanceof User) {
                return (User) next;
            }
        }
        return null;
    }

    private CustomerDTO toCustomerDto(final User user) throws RepositoryException {
        CustomerDTO dto = new CustomerDTO();
        dto.setUserId(user.getID());
        dto.setFullName(getUserProperty(user, "profile/givenName", user.getID()));
        dto.setEmail(getUserProperty(user, "profile/email", ""));
        dto.setPhone(getUserProperty(user, "profile/phone", ""));
        dto.setNewsletterOptIn(Boolean.parseBoolean(getUserProperty(user, "profile/newsletterOptIn", "false")));
        dto.setAuthenticated(true);
        return dto;
    }

    private String getUserProperty(final User user, final String relPath, final String defaultVal)
            throws RepositoryException {
        Value[] values = user.getProperty(relPath);
        if (values != null && values.length > 0 && values[0] != null) {
            return values[0].getString();
        }
        return defaultVal;
    }

    private String buildCustomerUserId(final String email) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(email.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder("ss_");
            for (int i = 0; i < 8; i++) {
                hex.append(String.format("%02x", hash[i]));
            }
            return hex.toString();
        } catch (GeneralSecurityException e) {
            return "ss_" + Math.abs(email.hashCode());
        }
    }

    private String signPayload(final String payloadB64) {
        try {
            String secret = configService != null && StringUtils.isNotBlank(configService.getSessionSecret())
                    ? configService.getSessionSecret()
                    : "ShopSphere-Fallback-Secret";
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sigBytes = mac.doFinal(payloadB64.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(sigBytes);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 algorithm unavailable", e);
        }
    }
}
