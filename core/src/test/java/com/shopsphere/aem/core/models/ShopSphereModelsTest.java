package com.shopsphere.aem.core.models;

import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.testcontext.AppAemContext;
import com.shopsphere.aem.core.testcontext.TestResolverHelper;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(AemContextExtension.class)
class ShopSphereModelsTest {

    private final AemContext context = AppAemContext.newAemContext();

    @BeforeEach
    void setup() {
        TestResolverHelper.registerDefaultConfig(context);

        ProductDTO prod = new ProductDTO();
        prod.setSku("SS-EL-101");
        prod.setTitle("AeroSound Pro ANC");
        prod.setCategory("electronics");
        prod.setPrice(18999.0);

        CategoryDTO cat = new CategoryDTO();
        cat.setCategoryId("electronics");
        cat.setTitle("Electronics");
        cat.setProductCount(4);

        ProductCatalogService mockCatalog = Mockito.mock(ProductCatalogService.class);
        Mockito.when(mockCatalog.getAllCategories()).thenReturn(Collections.singletonList(cat));
        Mockito.when(mockCatalog.getFeaturedProducts(Mockito.anyInt())).thenReturn(Collections.singletonList(prod));
        Mockito.when(mockCatalog.searchProducts(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(Collections.singletonList(prod));
        Mockito.when(mockCatalog.getProductBySku("SS-EL-101")).thenReturn(Optional.of(prod));
        Mockito.when(mockCatalog.getRelatedProducts("SS-EL-101", 4)).thenReturn(Collections.emptyList());

        context.registerService(ProductCatalogService.class, mockCatalog);
        context.addModelsForPackage("com.shopsphere.aem.core.models");
    }

    @Test
    void testHeaderFooterHeroAndCartModels() {
        Resource headerRes = context.create().resource("/content/header",
                "sling:resourceType", HeaderModel.RESOURCE_TYPE, "brandName", "ShopSphere");
        context.currentResource(headerRes);
        HeaderModel header = context.request().adaptTo(HeaderModel.class);
        assertNotNull(header);
        assertEquals("ShopSphere", header.getBrandName());
        assertEquals(1, header.getCategories().size());

        Resource footerRes = context.create().resource("/content/footer",
                "sling:resourceType", FooterModel.RESOURCE_TYPE);
        FooterModel footer = footerRes.adaptTo(FooterModel.class);
        assertNotNull(footer);
        assertEquals("support@shopsphere.com", footer.getSupportEmail());

        Resource heroRes = context.create().resource("/content/hero",
                "sling:resourceType", HeroBannerModel.RESOURCE_TYPE, "title", "Hero Title");
        HeroBannerModel hero = heroRes.adaptTo(HeroBannerModel.class);
        assertNotNull(hero);
        assertEquals("Hero Title", hero.getTitle());

        Resource cartRes = context.create().resource("/content/cart",
                "sling:resourceType", ShoppingCartModel.RESOURCE_TYPE);
        ShoppingCartModel cart = cartRes.adaptTo(ShoppingCartModel.class);
        assertNotNull(cart);
        assertEquals(1999.0, cart.getFreeShippingThreshold());
    }

    @Test
    void testCatalogPdpCategorySearchContactAuthModels() {
        Resource catalogRes = context.create().resource("/content/catalog",
                "sling:resourceType", ProductCatalogModel.RESOURCE_TYPE, "mode", "featured", "maxItems", 4);
        context.currentResource(catalogRes);
        ProductCatalogModel catalog = context.request().adaptTo(ProductCatalogModel.class);
        assertNotNull(catalog);
        assertTrue(catalog.isFeaturedMode());
        assertFalse(catalog.isShowFilters());
        assertEquals(1, catalog.getProducts().size());

        Resource pdpRes = context.create().resource("/content/pdp",
                "sling:resourceType", ProductDetailModel.RESOURCE_TYPE, "defaultSku", "SS-EL-101");
        context.currentResource(pdpRes);
        ProductDetailModel pdp = context.request().adaptTo(ProductDetailModel.class);
        assertNotNull(pdp);
        assertTrue(pdp.isFound());
        assertEquals("AeroSound Pro ANC", pdp.getProduct().getTitle());

        Resource catRes = context.create().resource("/content/cat",
                "sling:resourceType", CategoryShowcaseModel.RESOURCE_TYPE, "mode", "landing");
        context.currentResource(catRes);
        CategoryShowcaseModel showcase = context.request().adaptTo(CategoryShowcaseModel.class);
        assertNotNull(showcase);
        assertEquals(1, showcase.getCategoryProducts().size());

        Resource searchRes = context.create().resource("/content/search",
                "sling:resourceType", ProductSearchModel.RESOURCE_TYPE);
        context.currentResource(searchRes);
        context.request().setQueryString("q=AeroSound");
        ProductSearchModel search = context.request().adaptTo(ProductSearchModel.class);
        assertNotNull(search);
        assertEquals("AeroSound", search.getQuery());
        assertEquals(1, search.getResultCount());

        Resource contactRes = context.create().resource("/content/contact",
                "sling:resourceType", ContactFormModel.RESOURCE_TYPE);
        assertNotNull(contactRes.adaptTo(ContactFormModel.class));

        Resource authRes = context.create().resource("/content/auth",
                "sling:resourceType", AuthFormModel.RESOURCE_TYPE, "mode", "register");
        AuthFormModel auth = authRes.adaptTo(AuthFormModel.class);
        assertNotNull(auth);
        assertTrue(auth.isRegisterMode());
    }

    @Test
    void testAnalyticsConfigModelDisabledByDefault() {
        AnalyticsConfigModel disabledDefault = context.request().adaptTo(AnalyticsConfigModel.class);
        assertNotNull(disabledDefault);
        assertFalse(disabledDefault.isGaEnabled());
        assertEquals("", disabledDefault.getGaMeasurementId());
    }
}
