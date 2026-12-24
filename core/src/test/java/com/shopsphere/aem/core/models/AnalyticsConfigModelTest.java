package com.shopsphere.aem.core.models;

import com.day.cq.wcm.api.WCMMode;
import com.shopsphere.aem.core.services.impl.ShopSphereConfigServiceImpl;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class AnalyticsConfigModelTest {

    private final AemContext context = AppAemContext.newAemContext();

    @Test
    void testValidGaIdEnabledOutsideAuthorEdit() {
        context.registerInjectActivateService(new ShopSphereConfigServiceImpl(),
                Collections.singletonMap("gaMeasurementId", "g-demo12345"));
        context.addModelsForPackage("com.shopsphere.aem.core.models");
        WCMMode.DISABLED.toRequest(context.request());

        AnalyticsConfigModel model = context.request().adaptTo(AnalyticsConfigModel.class);
        assertNotNull(model);
        assertTrue(model.isGaEnabled());
        assertEquals("G-DEMO12345", model.getGaMeasurementId());
    }

    @Test
    void testDisabledInAuthorEditMode() {
        context.registerInjectActivateService(new ShopSphereConfigServiceImpl(),
                Collections.singletonMap("gaMeasurementId", "G-DEMO12345"));
        context.addModelsForPackage("com.shopsphere.aem.core.models");
        WCMMode.EDIT.toRequest(context.request());

        AnalyticsConfigModel model = context.request().adaptTo(AnalyticsConfigModel.class);
        assertNotNull(model);
        assertFalse(model.isGaEnabled());
    }

    @Test
    void testInvalidGaIdRejected() {
        context.registerInjectActivateService(new ShopSphereConfigServiceImpl(),
                Collections.singletonMap("gaMeasurementId", "invalid<script>"));
        context.addModelsForPackage("com.shopsphere.aem.core.models");
        WCMMode.DISABLED.toRequest(context.request());

        AnalyticsConfigModel model = context.request().adaptTo(AnalyticsConfigModel.class);
        assertNotNull(model);
        assertFalse(model.isGaEnabled());
    }
}
