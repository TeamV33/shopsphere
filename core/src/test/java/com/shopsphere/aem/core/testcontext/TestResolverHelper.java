package com.shopsphere.aem.core.testcontext;

import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import com.shopsphere.aem.core.services.impl.ShopSphereConfigServiceImpl;
import io.wcm.testing.mock.aem.junit5.AemContext;
import org.apache.sling.api.resource.ResourceResolver;

import java.lang.reflect.Proxy;
import java.util.Collections;

/**
 * Test utilities providing non-closing ResourceResolver proxies and default OSGi config services for AEM Mocks.
 */
public final class TestResolverHelper {

    private TestResolverHelper() {
    }

    public static ResourceResolverService nonClosingResolverService(final AemContext context) {
        return () -> (ResourceResolver) Proxy.newProxyInstance(
                ResourceResolver.class.getClassLoader(),
                new Class<?>[] { ResourceResolver.class },
                (proxy, method, args) -> {
                    if ("close".equals(method.getName())) {
                        return null;
                    }
                    return method.invoke(context.resourceResolver(), args);
                }
        );
    }

    public static ShopSphereConfigService registerDefaultConfig(final AemContext context) {
        return context.registerInjectActivateService(new ShopSphereConfigServiceImpl(), Collections.emptyMap());
    }
}
