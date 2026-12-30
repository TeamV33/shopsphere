package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.WishlistService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceUtil;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Stores customer wishlist SKUs as multi-value String properties under /var/shopsphere/wishlists.
 */
@Component(service = WishlistService.class)
public class WishlistServiceImpl implements WishlistService {

    private static final Logger LOG = LoggerFactory.getLogger(WishlistServiceImpl.class);
    static final String WISHLISTS_ROOT = "/var/shopsphere/wishlists";

    @Reference
    private ResourceResolverService resourceResolverService;

    @Override
    public List<String> getWishlistSkus(final String customerEmail) {
        String key = hashEmail(customerEmail);
        if (StringUtils.isBlank(key)) {
            return Collections.emptyList();
        }
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource node = resolver.getResource(WISHLISTS_ROOT + "/" + key);
            if (node == null) {
                return Collections.emptyList();
            }
            String[] existing = node.getValueMap().get("skus", new String[0]);
            return new ArrayList<>(Arrays.asList(existing));
        } catch (LoginException e) {
            LOG.error("Unable to read wishlist for {}", customerEmail, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<String> toggleWishlistSku(final String customerEmail, final String sku) {
        String normalizedSku = StringUtils.trimToEmpty(sku).toUpperCase(Locale.ROOT);
        String key = hashEmail(customerEmail);
        if (StringUtils.isBlank(normalizedSku) || StringUtils.isBlank(key)) {
            return getWishlistSkus(customerEmail);
        }
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource node = getOrCreateUserWishlist(resolver, key, customerEmail);
            ModifiableValueMap props = node.adaptTo(ModifiableValueMap.class);
            Set<String> set = new LinkedHashSet<>(Arrays.asList(props.get("skus", new String[0])));
            if (!set.remove(normalizedSku)) {
                set.add(normalizedSku);
            }
            props.put("skus", set.toArray(new String[0]));
            resolver.commit();
            return new ArrayList<>(set);
        } catch (LoginException | PersistenceException e) {
            LOG.error("Unable to toggle wishlist SKU {} for {}", normalizedSku, customerEmail, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<String> syncWishlistSkus(final String customerEmail, final List<String> skus) {
        String key = hashEmail(customerEmail);
        if (StringUtils.isBlank(key)) {
            return Collections.emptyList();
        }
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            Resource node = getOrCreateUserWishlist(resolver, key, customerEmail);
            ModifiableValueMap props = node.adaptTo(ModifiableValueMap.class);
            Set<String> set = new LinkedHashSet<>(Arrays.asList(props.get("skus", new String[0])));
            if (skus != null) {
                for (String s : skus) {
                    String clean = StringUtils.trimToEmpty(s).toUpperCase(Locale.ROOT);
                    if (StringUtils.isNotBlank(clean)) {
                        set.add(clean);
                    }
                }
            }
            props.put("skus", set.toArray(new String[0]));
            resolver.commit();
            return new ArrayList<>(set);
        } catch (LoginException | PersistenceException e) {
            LOG.error("Unable to sync wishlist for {}", customerEmail, e);
            return Collections.emptyList();
        }
    }

    private Resource getOrCreateUserWishlist(final ResourceResolver resolver, final String key, final String email)
            throws PersistenceException {
        Resource root = ResourceUtil.getOrCreateResource(resolver, WISHLISTS_ROOT,
                Collections.singletonMap("jcr:primaryType", "sling:Folder"), "sling:Folder", true);
        Resource existing = root.getChild(key);
        if (existing != null) {
            return existing;
        }
        return resolver.create(root, key, Collections.singletonMap("customerEmail", email.trim().toLowerCase(Locale.ROOT)));
    }

    private String hashEmail(final String email) {
        String clean = StringUtils.trimToEmpty(email).toLowerCase(Locale.ROOT);
        if (StringUtils.isBlank(clean)) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(clean.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 12 && i < digest.length; i++) {
                hex.append(String.format("%02x", digest[i]));
            }
            return "wl-" + hex;
        } catch (NoSuchAlgorithmException e) {
            return "wl-" + Math.abs(clean.hashCode());
        }
    }
}
