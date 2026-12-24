package com.shopsphere.aem.core.services;

import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;

/**
 * Provides scoped JCR ResourceResolvers backed by the ShopSphere service user.
 */
public interface ResourceResolverService {

    /**
     * Opens a service ResourceResolver mapped to {@code shopsphere-service}.
     * Callers are responsible for closing the returned resolver.
     *
     * @return open service ResourceResolver
     * @throws LoginException if service user mapping is missing or unauthorized
     */
    ResourceResolver getServiceResolver() throws LoginException;
}
