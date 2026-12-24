package com.shopsphere.aem.core.services.impl;

import com.adobe.cq.dam.cfm.ContentElement;
import com.adobe.cq.dam.cfm.ContentFragment;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.SearchResult;
import com.shopsphere.aem.core.models.dto.CategoryDTO;
import com.shopsphere.aem.core.models.dto.ProductDTO;
import com.shopsphere.aem.core.services.ProductCatalogService;
import com.shopsphere.aem.core.services.ResourceResolverService;
import com.shopsphere.aem.core.services.ShopSphereConfigService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Catalog service querying Product and Category Content Fragments via AEM QueryBuilder,
 * ContentFragment APIs, and JCR ValueMap fallbacks.
 */
@Component(service = ProductCatalogService.class)
public class ProductCatalogServiceImpl implements ProductCatalogService {

    private static final Logger LOG = LoggerFactory.getLogger(ProductCatalogServiceImpl.class);
    private static final String MASTER_DATA_REL_PATH = "jcr:content/data/master";
    private static final String JCR_CONTENT = "jcr:content";

    @Reference
    private ResourceResolverService resourceResolverService;

    @Reference
    private ShopSphereConfigService configService;

    @Reference(cardinality = ReferenceCardinality.OPTIONAL)
    private QueryBuilder queryBuilder;

    @Override
    public List<ProductDTO> getAllProducts() {
        Map<String, String> categoryTitles = getAllCategories().stream()
                .collect(Collectors.toMap(CategoryDTO::getCategoryId, CategoryDTO::getTitle, (a, b) -> a));

        List<ProductDTO> products = new ArrayList<>();
        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            List<Resource> assetResources = findContentFragmentAssets(resolver, configService.getCatalogRootPath());
            for (Resource asset : assetResources) {
                ProductDTO product = mapProduct(asset, categoryTitles);
                if (product != null) {
                    products.add(product);
                }
            }
        } catch (LoginException e) {
            LOG.error("Unable to acquire service ResourceResolver for product catalog", e);
        }
        products.sort(Comparator.comparing(ProductDTO::isFeatured).reversed()
                .thenComparing(ProductDTO::getTitle, Comparator.nullsLast(String::compareToIgnoreCase)));
        return products;
    }

    @Override
    public List<ProductDTO> getFeaturedProducts(final int limit) {
        int safeLimit = limit > 0 ? limit : 8;
        List<ProductDTO> all = getAllProducts();
        List<ProductDTO> featured = all.stream()
                .filter(ProductDTO::isFeatured)
                .limit(safeLimit)
                .collect(Collectors.toList());
        if (featured.isEmpty()) {
            return all.stream().limit(safeLimit).collect(Collectors.toList());
        }
        return featured;
    }

    @Override
    public List<ProductDTO> searchProducts(final String query, final String category,
            final String sortBy, final Double minPrice, final Double maxPrice) {
        String normalizedQuery = StringUtils.trimToEmpty(query).toLowerCase(Locale.ROOT);
        String normalizedCategory = StringUtils.trimToEmpty(category).toLowerCase(Locale.ROOT);

        List<ProductDTO> filtered = getAllProducts().stream()
                .filter(p -> matchesCategory(p, normalizedCategory))
                .filter(p -> matchesQuery(p, normalizedQuery))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .collect(Collectors.toList());

        sortProducts(filtered, sortBy);
        return filtered;
    }

    @Override
    public Optional<ProductDTO> getProductBySku(final String sku) {
        if (StringUtils.isBlank(sku)) {
            return Optional.empty();
        }
        String target = sku.trim();
        return getAllProducts().stream()
                .filter(p -> target.equalsIgnoreCase(p.getSku()) || target.equalsIgnoreCase(p.getSlug()))
                .findFirst();
    }

    @Override
    public List<ProductDTO> getRelatedProducts(final String sku, final int limit) {
        int safeLimit = limit > 0 ? limit : 4;
        List<ProductDTO> all = getAllProducts();
        Optional<ProductDTO> current = all.stream()
                .filter(p -> StringUtils.equalsIgnoreCase(p.getSku(), sku))
                .findFirst();

        String category = current.map(ProductDTO::getCategory).orElse("");
        List<ProductDTO> related = all.stream()
                .filter(p -> !StringUtils.equalsIgnoreCase(p.getSku(), sku))
                .filter(p -> StringUtils.isBlank(category) || StringUtils.equalsIgnoreCase(category, p.getCategory()))
                .limit(safeLimit)
                .collect(Collectors.toList());

        if (related.size() < safeLimit) {
            for (ProductDTO candidate : all) {
                if (!StringUtils.equalsIgnoreCase(candidate.getSku(), sku)
                        && related.stream().noneMatch(r -> StringUtils.equalsIgnoreCase(r.getSku(), candidate.getSku()))) {
                    related.add(candidate);
                    if (related.size() >= safeLimit) {
                        break;
                    }
                }
            }
        }
        return related;
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        List<CategoryDTO> categories = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();

        try (ResourceResolver resolver = resourceResolverService.getServiceResolver()) {
            List<Resource> productAssets = findContentFragmentAssets(resolver, configService.getCatalogRootPath());
            for (Resource asset : productAssets) {
                ValueMap master = getMasterData(asset);
                String cat = getStringValue(asset, master, "category", "");
                if (StringUtils.isNotBlank(cat)) {
                    counts.merge(cat.toLowerCase(Locale.ROOT), 1, Integer::sum);
                }
            }

            List<Resource> categoryAssets = findContentFragmentAssets(resolver, configService.getCategoryRootPath());
            for (Resource asset : categoryAssets) {
                CategoryDTO dto = mapCategory(asset, counts);
                if (dto != null) {
                    categories.add(dto);
                }
            }
        } catch (LoginException e) {
            LOG.error("Unable to acquire service ResourceResolver for categories", e);
        }

        categories.sort(Comparator.comparingInt(CategoryDTO::getDisplayOrder)
                .thenComparing(CategoryDTO::getTitle, Comparator.nullsLast(String::compareToIgnoreCase)));
        return categories;
    }

    private List<Resource> findContentFragmentAssets(final ResourceResolver resolver, final String rootPath) {
        if (resolver == null || StringUtils.isBlank(rootPath)) {
            return Collections.emptyList();
        }
        Resource root = resolver.getResource(rootPath);
        if (root == null) {
            LOG.debug("Catalog/category root path does not exist yet: {}", rootPath);
            return Collections.emptyList();
        }

        List<Resource> results = new ArrayList<>();
        Session session = resolver.adaptTo(Session.class);
        if (queryBuilder != null && session != null) {
            Map<String, String> predicates = new HashMap<>();
            predicates.put("path", rootPath);
            predicates.put("type", "dam:Asset");
            predicates.put("property", "jcr:content/contentFragment");
            predicates.put("property.value", "true");
            predicates.put("p.limit", "-1");

            Query query = queryBuilder.createQuery(PredicateGroup.create(predicates), session);
            if (query != null) {
                SearchResult searchResult = query.getResult();
                if (searchResult != null) {
                    Iterator<Resource> hits = searchResult.getResources();
                    while (hits.hasNext()) {
                        results.add(hits.next());
                    }
                }
            }
        }

        if (results.isEmpty()) {
            collectFragmentsByTraversal(root, results);
        }
        return results;
    }

    private void collectFragmentsByTraversal(final Resource folder, final List<Resource> collector) {
        for (Resource child : folder.getChildren()) {
            if (JCR_CONTENT.equals(child.getName())) {
                continue;
            }
            if (isContentFragmentAsset(child)) {
                collector.add(child);
            } else {
                collectFragmentsByTraversal(child, collector);
            }
        }
    }

    private boolean isContentFragmentAsset(final Resource resource) {
        Resource jcrContent = resource.getChild(JCR_CONTENT);
        if (jcrContent == null) {
            return false;
        }
        Boolean isCf = jcrContent.getValueMap().get("contentFragment", Boolean.class);
        return Boolean.TRUE.equals(isCf) || resource.getChild(MASTER_DATA_REL_PATH) != null;
    }

    private ProductDTO mapProduct(final Resource asset, final Map<String, String> categoryTitles) {
        ValueMap master = getMasterData(asset);
        String sku = getStringValue(asset, master, "sku", "");
        String title = getStringValue(asset, master, "title", asset.getName());
        if (StringUtils.isBlank(sku) && StringUtils.isBlank(title)) {
            return null;
        }

        ProductDTO dto = new ProductDTO();
        dto.setSku(StringUtils.defaultIfBlank(sku, asset.getName().toUpperCase(Locale.ROOT)));
        dto.setTitle(title);
        dto.setSlug(getStringValue(asset, master, "slug", asset.getName()));
        String category = getStringValue(asset, master, "category", "general").toLowerCase(Locale.ROOT);
        dto.setCategory(category);
        dto.setCategoryLabel(categoryTitles.getOrDefault(category, formatCategoryLabel(category)));
        dto.setBrand(getStringValue(asset, master, "brand", "ShopSphere"));
        dto.setPrice(getDoubleValue(asset, master, "price", 0.0));
        dto.setOriginalPrice(getDoubleValue(asset, master, "originalPrice", 0.0));
        dto.setRating(getDoubleValue(asset, master, "rating", 4.5));
        dto.setReviewCount(getIntValue(asset, master, "reviewCount", 0));
        dto.setStock(getIntValue(asset, master, "stock", 0));
        dto.setShortDescription(getStringValue(asset, master, "shortDescription", ""));
        dto.setDescription(getStringValue(asset, master, "description", dto.getShortDescription()));
        dto.setSpecifications(getListValue(asset, master, "specifications"));
        dto.setImagePath(getStringValue(asset, master, "imagePath", "/content/dam/shopsphere/images/hero-showcase.jpg"));
        dto.setFeatured(getBooleanValue(asset, master, "featured", false));
        dto.setBadge(getStringValue(asset, master, "badge", ""));
        dto.setVariants(getListValue(asset, master, "variants"));
        dto.setPath(asset.getPath());
        return dto;
    }

    private CategoryDTO mapCategory(final Resource asset, final Map<String, Integer> counts) {
        ValueMap master = getMasterData(asset);
        String categoryId = getStringValue(asset, master, "categoryId", asset.getName()).toLowerCase(Locale.ROOT);
        String title = getStringValue(asset, master, "title", formatCategoryLabel(categoryId));

        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(categoryId);
        dto.setTitle(title);
        dto.setDescription(getStringValue(asset, master, "description", ""));
        dto.setImagePath(getStringValue(asset, master, "imagePath", "/content/dam/shopsphere/images/cat-electronics.jpg"));
        dto.setDisplayOrder(getIntValue(asset, master, "displayOrder", 99));
        dto.setFeatured(getBooleanValue(asset, master, "featured", true));
        dto.setProductCount(counts.getOrDefault(categoryId, 0));
        return dto;
    }

    private ValueMap getMasterData(final Resource asset) {
        Resource master = asset.getChild(MASTER_DATA_REL_PATH);
        return master != null ? master.getValueMap() : ValueMap.EMPTY;
    }

    private String getStringValue(final Resource asset, final ValueMap master, final String key, final String defaultVal) {
        try {
            ContentFragment cf = asset.adaptTo(ContentFragment.class);
            if (cf != null && cf.hasElement(key)) {
                ContentElement element = cf.getElement(key);
                if (element != null && StringUtils.isNotBlank(element.getContent())) {
                    return element.getContent().trim();
                }
            }
        } catch (RuntimeException e) {
            LOG.debug("Falling back to master ValueMap for {} ({})", asset.getPath(), e.getMessage());
        }
        String val = master.get(key, String.class);
        return StringUtils.isNotBlank(val) ? val.trim() : defaultVal;
    }

    private double getDoubleValue(final Resource asset, final ValueMap master, final String key, final double defaultVal) {
        Double fromMaster = master.get(key, Double.class);
        if (fromMaster != null) {
            return fromMaster;
        }
        String raw = getStringValue(asset, master, key, "");
        if (StringUtils.isNotBlank(raw)) {
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                LOG.debug("Invalid double value '{}' for field {}", raw, key);
            }
        }
        return defaultVal;
    }

    private int getIntValue(final Resource asset, final ValueMap master, final String key, final int defaultVal) {
        Integer fromMaster = master.get(key, Integer.class);
        if (fromMaster != null) {
            return fromMaster;
        }
        String raw = getStringValue(asset, master, key, "");
        if (StringUtils.isNotBlank(raw)) {
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                LOG.debug("Invalid integer value '{}' for field {}", raw, key);
            }
        }
        return defaultVal;
    }

    private boolean getBooleanValue(final Resource asset, final ValueMap master, final String key, final boolean defaultVal) {
        Boolean fromMaster = master.get(key, Boolean.class);
        if (fromMaster != null) {
            return fromMaster;
        }
        String raw = getStringValue(asset, master, key, "");
        return StringUtils.isNotBlank(raw) ? Boolean.parseBoolean(raw) : defaultVal;
    }

    private List<String> getListValue(final Resource asset, final ValueMap master, final String key) {
        String[] arrayVal = master.get(key, String[].class);
        if (arrayVal != null && arrayVal.length > 0) {
            return Arrays.stream(arrayVal)
                    .filter(StringUtils::isNotBlank)
                    .map(String::trim)
                    .collect(Collectors.toList());
        }
        String raw = getStringValue(asset, master, key, "");
        if (StringUtils.isBlank(raw)) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split("\\r?\\n|,"))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }

    private boolean matchesCategory(final ProductDTO product, final String normalizedCategory) {
        if (StringUtils.isBlank(normalizedCategory) || "all".equals(normalizedCategory)) {
            return true;
        }
        return normalizedCategory.equalsIgnoreCase(product.getCategory());
    }

    private boolean matchesQuery(final ProductDTO product, final String normalizedQuery) {
        if (StringUtils.isBlank(normalizedQuery)) {
            return true;
        }
        return containsIgnoreCase(product.getTitle(), normalizedQuery)
                || containsIgnoreCase(product.getSku(), normalizedQuery)
                || containsIgnoreCase(product.getBrand(), normalizedQuery)
                || containsIgnoreCase(product.getCategory(), normalizedQuery)
                || containsIgnoreCase(product.getCategoryLabel(), normalizedQuery)
                || containsIgnoreCase(product.getShortDescription(), normalizedQuery)
                || containsIgnoreCase(product.getDescription(), normalizedQuery);
    }

    private boolean containsIgnoreCase(final String value, final String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private void sortProducts(final List<ProductDTO> products, final String sortBy) {
        String key = StringUtils.trimToEmpty(sortBy).toLowerCase(Locale.ROOT);
        switch (key) {
            case "price-asc":
                products.sort(Comparator.comparingDouble(ProductDTO::getPrice));
                break;
            case "price-desc":
                products.sort(Comparator.comparingDouble(ProductDTO::getPrice).reversed());
                break;
            case "rating":
                products.sort(Comparator.comparingDouble(ProductDTO::getRating).reversed()
                        .thenComparingInt(ProductDTO::getReviewCount).reversed());
                break;
            case "title":
                products.sort(Comparator.comparing(ProductDTO::getTitle, Comparator.nullsLast(String::compareToIgnoreCase)));
                break;
            default:
                products.sort(Comparator.comparing(ProductDTO::isFeatured).reversed()
                        .thenComparingDouble(ProductDTO::getRating).reversed());
                break;
        }
    }

    private String formatCategoryLabel(final String categoryId) {
        if (StringUtils.isBlank(categoryId)) {
            return "General";
        }
        return Arrays.stream(categoryId.split("[-_]"))
                .filter(StringUtils::isNotBlank)
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining(" "));
    }
}
