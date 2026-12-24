package com.shopsphere.aem.core.services.impl;

import com.shopsphere.aem.core.services.ResourceResolverService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.Collections;
import java.util.Map;

/**
 * Provides ResourceResolver instances mapped to the ShopSphere service user.
 */
@Component(service = ResourceResolverService.class)
public class ResourceResolverServiceImpl implements ResourceResolverService {

    public static final String SUBSERVICE_NAME = "shopsphere-service";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    @Override
    public ResourceResolver getServiceResolver() throws LoginException {
        Map<String, Object> authInfo = Collections.singletonMap(ResourceResolverFactory.SUBSERVICE, SUBSERVICE_NAME);
        return resourceResolverFactory.getServiceResourceResolver(authInfo);
    }
}
