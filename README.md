# ShopSphere – Enterprise E-Commerce Platform on AEM

ShopSphere is an end-to-end enterprise e-commerce storefront built on **Adobe Experience Manager (AEM)** using Maven Multi-Module architecture, Core Components proxies, Bootstrap 5, TypeScript + Fetch API, HTL, Sling Models, Sling Servlets, OSGi Services, QueryBuilder, Content Fragments, Jackrabbit UserManager, Sling RepoInit, AEM Workflows, and JUnit 5 / Mockito / AEM Mocks.

---

## Multi-Module Architecture

| Module | Purpose |
| --- | --- |
| `core` | OSGi bundle (`com.shopsphere.aem.core`): DTOs, OSGi Services, QueryBuilder Catalog, Cart/Order & Contact Services, Jackrabbit `UserManager` Auth, `InquiryReviewWorkflowProcess`, Sling Models, Sling Servlets, and JUnit 5 + AEM Mocks unit tests. |
| `ui.frontend` | Webpack 5 + Sass + Bootstrap 5 + TypeScript + ESLint + Fetch API modules generating `clientlib-site` and `clientlib-dependencies` into `ui.apps`. |
| `ui.apps` | Core Component proxies (`/apps/shopsphere/components/*`), 10 custom ShopSphere HTL components + Touch UI `_cq_dialog`s, shared `commons/product-card.html`, and ClientLibs. |
| `ui.apps.structure` | FileVault repository structure package defining `/apps/shopsphere` and `/content/dam/shopsphere` roots. |
| `ui.config` | Runmode OSGi configurations (`.cfg.json`), `ShopSphereConfigServiceImpl`, `ServiceUserMapperImpl.amended`, and Sling RepoInit (`shopsphere-service` user, `/var/shopsphere/*`, `/home/users/shopsphere`, ACLs). |
| `ui.content` | Editable Templates, Policies, Content Fragment Models (`product`, `category`), 5 Category Content Fragments, 12 Product Content Fragments, 19 local DAM SVG assets, AEM Workflow Model (`shopsphere-inquiry-review`), Experience Fragments (Header/Footer), and all 10 storefront pages. |
| `all` | Container package embedding `core`, `ui.apps`, `ui.apps.structure`, `ui.config`, and `ui.content` for single-package deployment + `aemanalyser` validation. |
| `dispatcher` | Apache HTTP Server & Dispatcher configuration (`filters.any`, `rewrite.rules`, `custom.vars`, `available_vhosts`, `available_farms`). |
| `it.tests` / `ui.tests` | AEM Integration & Cypress UI testing modules. |

---

## Storefront Pages (`/content/shopsphere/us/en`)

1. **Home Page** (`/content/shopsphere/us/en.html`)
2. **Product Listing Page (PLP)** (`/content/shopsphere/us/en/products.html`)
3. **Product Details Page (PDP)** (`/content/shopsphere/us/en/product-details.html?sku=SS-EL-101`)
4. **Category Page** (`/content/shopsphere/us/en/categories.html`)
5. **Search Results Page** (`/content/shopsphere/us/en/search.html`)
6. **Shopping Cart & Checkout** (`/content/shopsphere/us/en/cart.html`) — Promo codes: `WELCOME15`, `SAVE10`, `FREESHIP`
7. **Contact Us** (`/content/shopsphere/us/en/contact-us.html`) — Persists to `/var/shopsphere/inquiries` & starts AEM Workflow
8. **Registration Page** (`/content/shopsphere/us/en/register.html`) — Creates Oak customer users under `/home/users/shopsphere`
9. **Login Page** (`/content/shopsphere/us/en/login.html`) — Verifies credentials via `SlingRepository` + signed `HttpOnly` cookie
10. **About Us** (`/content/shopsphere/us/en/about-us.html`)

---

## REST Sling Servlet Endpoints

- `GET /bin/shopsphere/products` — Supports `?q=`, `?category=`, `?sort=`, `?minPrice=`, `?maxPrice=`, `?sku=`, `?featured=true`
- `POST /bin/shopsphere/cart` — `action=calculate` (server-side pricing/tax/shipping/promo) and `action=checkout` (JCR order persistence + workflow)
- `POST /bin/shopsphere/contact` — Saves inquiry under `/var/shopsphere/inquiries` and runs `shopsphere-inquiry-review` workflow
- `GET / POST /bin/shopsphere/auth` — Session check, `register`, `login`, `logout`

---

## Build, Test, and Deploy Commands (Windows PowerShell)

```powershell
# 1. Build entire multi-module project & run JUnit 5 + AEM Mocks + HTL + FileVault + AEM Analyser
cd "C:\Users\vishnu vardhan reddy\Desktop\AEM\shopsphere"
mvn clean install

# 2. Deploy full package to AEM Author (http://localhost:4502)
mvn clean install -PautoInstallSinglePackage

# 3. Deploy full package to AEM Publish (http://localhost:4503)
mvn install -PautoInstallSinglePackagePublish -DskipTests -pl all

# 4. Fast Frontend Development Watch (ui.frontend)
cd ui.frontend
npm run prod
```

## Notes for Local AEM 6.5 vs Cloud Ready SDK

- The local runtime in `C:\Users\vishnu vardhan reddy\Desktop\AEM\crx-quickstart` is `cq-quickstart-cloudready-2024.8.17465` with Core Components `2.26.0` and JDK `17`.
- `shopsphere/pom.xml` pins `aem.sdk.api` to `2024.8.17465.20240813T175259Z-240800` and `core.wcm.components.version` to `2.26.0` so OSGi imports resolve seamlessly on your local Author and Publish instances while implementing all classic AEM 6.5 APIs (`Sling Models`, `QueryBuilder`, `ContentFragment`, `UserManager`, `WorkflowProcess`, `ResourceResolver`, `ValueMap`, `ClientLibs`, `HTL`).
