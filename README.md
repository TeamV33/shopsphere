# ShopSphere – Enterprise E-Commerce Platform on Adobe Experience Manager (AEM)

Complete Project Report, Architecture Reference, Developer Guide, and Live Verification Runbook for **ShopSphere** (`com.shopsphere.aem:shopsphere`).

---

## 1. Project Overview & Environment

**ShopSphere** is a full-stack enterprise e-commerce storefront built on **Adobe Experience Manager (AEM)** using a standard Maven multi-module architecture, Adobe Core Component proxies, custom HTL/Sling Model components, Bootstrap 5 + TypeScript + Fetch API ClientLibs, OSGi Services, Sling Servlets, JCR QueryBuilder, Content Fragments, Jackrabbit `UserManager`, Sling RepoInit, AEM Granite Workflows, Dispatcher configuration, and JUnit 5 / Mockito / AEM Mocks tests.

### Verified Local Development Environment

| Component | Verified Value / Path |
| --- | --- |
| **Workspace Root** | `C:\Users\vishnu vardhan reddy\Desktop\AEM` |
| **ShopSphere Project Root** | `C:\Users\vishnu vardhan reddy\Desktop\AEM\shopsphere` |
| **AEM Runtime JAR** | `crx-quickstart\app\cq-quickstart-cloudready-2024.8.17465.20240813T175259Z-240800-standalone-quickstart.jar` |
| **AEM API Dependency** | `com.adobe.aem:aem-sdk-api:2024.8.17465.20240813T175259Z-240800` |
| **Core Components** | `2.26.0` (`core.wcm.components.core-2.26.0.jar`) |
| **Java / JDK** | Oracle JDK `17.0.12` (`C:\Program Files\Java\jdk-17`, Maven compiler `--release 11`) |
| **Apache Maven** | `3.10.0` (`C:\Program Files\apache-maven-3.10.0`) |
| **Node.js / npm** | System `v20.12.2` / `10.5.0` (Maven `frontend-maven-plugin` uses `v16.17.0` / `8.15.0` for `ui.frontend` and `v18.14.2` / `9.5.0` for `ui.tests`) |
| **Dispatcher Tools** | `C:\Users\vishnu vardhan reddy\Desktop\AEM\dispatcher-tools` (`aem-sdk-dispatcher-tools-2.0.222`) |
| **Git** | `2.45.2.windows.1` (initialized on branch `main`) |

> **AEM 6.5 vs. Local SDK Alignment Note:**  
> Your local quickstart (`2024.8.17465`) runs Core Components `2.26.0` on JDK 17. Pinning `aem.sdk.api` to `2024.8.17465.20240813T175259Z-240800` and `core.wcm.components.version` to `2.26.0` ensures OSGi `Import-Package` headers resolve cleanly on Author (`4502`) and Publish (`4503`) while implementing classic AEM 6.5 enterprise patterns (`Sling Models`, `Sling Servlets`, `OSGi Services`, `QueryBuilder`, `Content Fragments`, `ResourceResolver`, `ValueMap`, `UserManager`, `WorkflowProcess`, `HTL`, and `ClientLibs`).

---

## 2. Technology Stack Summary

| Layer | Technologies Used |
| --- | --- |
| **Frontend** | HTML5, CSS3/Sass, Bootstrap `5.3.3`, `@popperjs/core` `2.11.8`, TypeScript `4.8.2`, ESLint, Webpack `5.76.0`, Fetch API, `localStorage`, AEM Client Libraries (`aem-clientlib-generator`) |
| **Templating & Authoring** | HTL (Sightly), Coral UI 3 Touch UI Dialogs (`_cq_dialog`), Editable Templates, Policies, Experience Fragments (Header/Footer), Adobe Core Components (`v1/v2/v3` proxies) |
| **Backend (OSGi / Sling / JCR)** | Java 17 (bytecode 11), Sling Models + Jackson Exporter (`.model.json`), Sling Servlets (`@SlingServletPaths`), OSGi Declarative Services (`@Component`, `@ObjectClassDefinition`, `@Designate`), JCR `ResourceResolver`, `ValueMap`, `ModifiableValueMap`, `QueryBuilder`, `ContentFragment` API, Jackrabbit `UserManager`, `SlingRepository`, Sling RepoInit, Granite `WorkflowSession` & `WorkflowProcess` |
| **Build, Validation & Testing** | Maven Multi-Module, `bnd-maven-plugin`, `htl-maven-plugin`, `filevault-package-maven-plugin` (`1.3.6`), `aemanalyser-maven-plugin` (`1.4.10`), JUnit 5 (`junit-jupiter`), Mockito (`4.1.0`), AEM Mocks (`io.wcm.testing.aem-mock.junit5`), Dispatcher SDK Validator (`2.0.73`), Git |

---

## 3. Multi-Module Maven Architecture

| Module | Artifact ID | Responsibility |
| --- | --- | --- |
| **Root POM** | `shopsphere` | Parent POM, dependency management, plugin versions, `dispatcher` & all child module orchestration |
| **`core`** | `shopsphere.core` | OSGi bundle containing DTOs, OSGi Services, Sling Models, Sling Servlets, Workflow Process, and JUnit 5 tests |
| **`ui.frontend`** | `shopsphere.ui.frontend` | Bootstrap 5 + Sass + TypeScript + Webpack pipeline compiling `clientlib-site` and `clientlib-dependencies` into `ui.apps` |
| **`ui.apps.structure`** | `shopsphere.ui.apps.structure` | FileVault repository structure roots (`/apps`, `/apps/shopsphere`, `/content/dam/shopsphere`, etc.) |
| **`ui.apps`** | `shopsphere.ui.apps` | Core Component proxy components, 10 custom ShopSphere components, Touch UI dialogs, HTL templates, and ClientLibs |
| **`ui.config`** | `shopsphere.ui.config` | OSGi `.cfg.json` files, `ShopSphereConfigServiceImpl` settings, `ServiceUserMapperImpl.amended`, and Sling RepoInit scripts |
| **`ui.content`** | `shopsphere.ui.content` | Editable templates, policies, Content Fragment Models, 5 Category + 12 Product Content Fragments, 19 local SVG DAM assets, Workflow model, Header/Footer Experience Fragments, and all 10 pages |
| **`all`** | `shopsphere.all` | Container package embedding `core`, `ui.apps`, `ui.apps.structure`, `ui.config`, and `ui.content`; runs `aemanalyser` and deploys to Author (`4502`) & Publish (`4503`) |
| **`dispatcher`** | `shopsphere.dispatcher.cloud` | Apache HTTPD & Dispatcher configs (`filters.any`, `rewrite.rules`, `custom.vars`, vhosts, farms) |
| **`it.tests`** | `shopsphere.it.tests` | AEM HTTP integration test client skeleton |
| **`ui.tests`** | `com.adobe.cq.cloud.testing.ui.cypress.tests` | Cypress E2E UI testing scaffold |

---

## 4. All Live Links & Consoles

### A. Storefront Pages — AEM Publish (`http://localhost:4503`, Anonymous Access)

| # | Page Name | Storefront URL | Primary Components Used |
| --- | --- | --- | --- |
| 1 | **Home Page** | http://localhost:4503/content/shopsphere/us/en.html | `hero-banner`, `category-showcase` (`grid`), `product-catalog` (`featured`), Core `teaser` (x2) |
| 2 | **Product Listing (PLP)** | http://localhost:4503/content/shopsphere/us/en/products.html | Core `breadcrumb`, `product-catalog` (`plp` with live search/category/sort filters) |
| 3 | **Product Details (PDP)** | http://localhost:4503/content/shopsphere/us/en/product-details.html?sku=SS-EL-101 | `product-detail` (resolves `?sku=` or selector `.SS-EL-102.html` + related products) |
| 4 | **Category Page** | http://localhost:4503/content/shopsphere/us/en/categories.html?category=electronics | Core `breadcrumb`, `category-showcase` (`landing` with category cards & filtered items) |
| 5 | **Search Results Page** | http://localhost:4503/content/shopsphere/us/en/search.html?q=AeroSound | Core `breadcrumb`, `product-search` (QueryBuilder search + live Fetch search) |
| 6 | **Shopping Cart & Checkout** | http://localhost:4503/content/shopsphere/us/en/cart.html | Core `breadcrumb`, `shopping-cart` (live pricing, promos, checkout order creation) |
| 7 | **Contact Us Page** | http://localhost:4503/content/shopsphere/us/en/contact-us.html | Core `breadcrumb`, `contact-form` (JCR + Workflow), Core `accordion` (FAQ) |
| 8 | **Registration Page** | http://localhost:4503/content/shopsphere/us/en/register.html | Core `breadcrumb`, `auth-form` (`mode=register`, Oak `UserManager`) |
| 9 | **Login Page** | http://localhost:4503/content/shopsphere/us/en/login.html | Core `breadcrumb`, `auth-form` (`mode=login`, `SlingRepository` credential check) |
| 10 | **About Us Page** | http://localhost:4503/content/shopsphere/us/en/about-us.html | Core `breadcrumb`, `hero-banner`, Core `title`, Core `text`, Core `tabs`, Core `button` |

### B. AEM Author & Admin Consoles (`http://localhost:4502`, Default Login: `admin` / `admin`)

| Console / Tool | URL |
| --- | --- |
| **AEM Sites Console (ShopSphere)** | http://localhost:4502/sites.html/content/shopsphere/us/en |
| **Home Page Editor** | http://localhost:4502/editor.html/content/shopsphere/us/en.html |
| **Experience Fragments (Header/Footer)** | http://localhost:4502/aem/experience-fragments.html/content/experience-fragments/shopsphere/us/en/site |
| **DAM Assets & Content Fragments** | http://localhost:4502/assets.html/content/dam/shopsphere |
| **Content Fragment Models** | http://localhost:4502/libs/dam/cfm/models/console/content/models.html/conf/shopsphere |
| **Editable Templates** | http://localhost:4502/libs/wcm/core/content/sites/templates.html/conf/shopsphere |
| **Workflow Models** | http://localhost:4502/libs/cq/workflow/admin/console/content/models.html |
| **Workflow Instances (Live Executions)** | http://localhost:4502/libs/cq/workflow/admin/console/content/instances.html |
| **CRXDE Lite (Repository Browser)** | http://localhost:4502/crx/de/index.jsp |
| **CRX Package Manager** | http://localhost:4502/crx/packmgr/index.jsp |
| **OSGi Web Console (Bundles)** | http://localhost:4502/system/console/bundles |
| **OSGi `shopsphere.core` Bundle Status** | http://localhost:4502/system/console/bundles/shopsphere.core |
| **OSGi Configurations** | http://localhost:4502/system/console/configMgr |
| **Publish CRXDE Lite** | http://localhost:4503/crx/de/index.jsp |
| **Publish OSGi Bundles** | http://localhost:4503/system/console/bundles/shopsphere.core |

---

## 5. What Was Built Inside Each Module

### A. Backend (`core/src/main/java/com/shopsphere/aem/core`)

1. **DTOs (`models/dto/`)**
   - `ProductDTO` — Full product data, discount percentage calculation, USD formatting, default variant helper
   - `CategoryDTO` — Category metadata + computed product count
   - `CartItemRequest`, `CartItemDTO`, `CartSummaryDTO` — Line-item and totals contract
   - `CustomerDTO` — Authenticated customer profile summary

2. **OSGi Services (`services/` & `services/impl/`)**
   - `ShopSphereConfig` & `ShopSphereConfigServiceImpl` — `@ObjectClassDefinition` + `@Designate` exposing catalog/category/orders/inquiries/workflow paths, tax rate (`8%`), free shipping threshold (`$75`), flat shipping (`$7.99`), currency (`$`), and HMAC session secret.
   - `ResourceResolverServiceImpl` — Acquires scoped service resolvers via `ResourceResolverFactory.getServiceResourceResolver` using subservice `shopsphere-service`.
   - `ProductCatalogServiceImpl` — Uses AEM `QueryBuilder` (`dam:Asset` + `jcr:content/contentFragment=true`), adapts `Resource` to `ContentFragment` (`com.adobe.cq.dam.cfm.ContentFragment`) with `jcr:content/data/master` `ValueMap` fallback; supports keyword/SKU/brand search, category filtering, price filtering, sorting (`featured`, `price-asc`, `price-desc`, `rating`, `title`), and related products.
   - `CartOrderServiceImpl` — Authoritative server-side cart calculation from JCR product prices & stock, promo code evaluation (`WELCOME15` = 15% off, `SAVE10` = 10% off, `FREESHIP` = free standard shipping), persists confirmed orders under `/var/shopsphere/orders/ORD-...`, and launches AEM Workflow.
   - `ContactInquiryServiceImpl` — Validates inputs, persists inquiries under `/var/shopsphere/inquiries/INQ-...`, and starts AEM Workflow.
   - `CustomerAuthServiceImpl` — Creates customer accounts under `/home/users/shopsphere` via Jackrabbit `UserManager`, adds users to `shopsphere-customers`, verifies passwords via `SlingRepository.login(new SimpleCredentials(...))`, and issues/validates HMAC-SHA256 Base64URL signed session tokens.
   - `ShopSphereWorkflowSupport` — Shared Granite `WorkflowSession` launcher targeting `/var/workflow/models/shopsphere-inquiry-review` (with `/conf/global/settings/workflow/models/shopsphere-inquiry-review` fallback).

3. **Workflow Process (`workflows/`)**
   - `InquiryReviewWorkflowProcess` (`process.label=ShopSphere Inquiry & Order Review Process`) — Reads `WorkItem` payload path, classifies `assignedTeam` (`Order Fulfillment`, `Priority Support`, or `Customer Care`), writes `workflowStatus="REVIEWED"`, `reviewedBy`, and `reviewedAt` onto the JCR record.

4. **Sling Servlets (`servlets/`)**
   - `ProductSearchServlet` (`/bin/shopsphere/products`) — `GET` endpoint supporting `?sku=`, `?featured=true`, `?q=`, `?category=`, `?sort=`, `?minPrice=`, `?maxPrice=`
   - `CartServlet` (`/bin/shopsphere/cart`) — `POST` endpoint supporting `action=calculate` and `action=checkout`
   - `ContactServlet` (`/bin/shopsphere/contact`) — `POST` endpoint creating inquiry JCR nodes + starting workflow
   - `CustomerAuthServlet` (`/bin/shopsphere/auth`) — `GET` session lookup and `POST` `register`, `login`, `logout` with `HttpOnly; SameSite=Lax` cookie `shopsphere_session`
   - `ServletJsonSupport` — Shared Jackson JSON body reader, response writer, and cookie helper

5. **Sling Models (`models/`)**
   - `ShopSphereConstants` — Centralized page routes and query parameter utilities
   - `HeaderModel`, `FooterModel`, `HeroBannerModel`, `ProductCatalogModel`, `ProductDetailModel`, `CategoryShowcaseModel`, `ProductSearchModel`, `ShoppingCartModel`, `ContactFormModel`, `AuthFormModel` — All adaptable from `SlingHttpServletRequest` & `Resource`, Jackson-exportable (`.model.json`).

### B. Components & Frontend (`ui.apps` & `ui.frontend`)

- **Core Component Proxies (`/apps/shopsphere/components/`):** `accordion`, `breadcrumb`, `button`, `carousel`, `container`, `contentfragment`, `contentfragmentlist`, `download`, `embed`, `experiencefragment`, `form/*`, `image`, `languagenavigation`, `list`, `navigation`, `page`, `pdfviewer`, `progressbar`, `search`, `separator`, `tableofcontents`, `tabs`, `teaser`, `text`, `title`, `xfpage`.
- **Custom ShopSphere Components (`/apps/shopsphere/components/`):**
  - `commons/product-card.html` (shared HTL card template)
  - `header`, `footer` (`ShopSphere - Structure`)
  - `hero-banner`, `product-catalog`, `product-detail`, `category-showcase`, `product-search`, `shopping-cart`, `contact-form`, `auth-form` (`ShopSphere - Content`, each with Touch UI `_cq_dialog`).
- **Frontend (`ui.frontend/src/main/webpack/`):**
  - Sass theme (`site/_variables.scss`, `site/_base.scss`, `site/main.scss`, `site/styles/*.scss`)
  - TypeScript modules (`components/api-client.ts`, `cart-store.ts`, `product-card-renderer.ts`, `header.ts`, `product-catalog.ts`, `product-detail.ts`, `product-search.ts`, `shopping-cart.ts`, `contact-form.ts`, `auth-form.ts`, `index.ts`).

### C. OSGi Configs & RepoInit (`ui.config`)

- `RepositoryInitializer~shopsphere.cfg.json`:
  - Creates service user `shopsphere-service` (`system/shopsphere`)
  - Creates `/content/dam/shopsphere`, `/var/shopsphere/orders`, `/var/shopsphere/inquiries`, `/home/users/shopsphere`, `/home/groups/shopsphere`, and group `shopsphere-customers`
  - Grants JCR & user-management ACLs (`jcr:read`, `jcr:all`, `rep:userManagement`) to `shopsphere-service`
- `ServiceUserMapperImpl.amended~shopsphere.cfg.json` — Maps `shopsphere.core:shopsphere-service=[shopsphere-service]`
- `ShopSphereConfigServiceImpl.cfg.json` — Storefront defaults
- `LogManager.factory.config~shopsphere.cfg.json` — Writes `com.shopsphere.aem` logs to `logs/shopsphere.log`
- `config.author/CORSPolicyImpl~shopsphere.cfg.json` & `MobileEmulatorProvider~shopsphere.cfg.json`

### D. Catalog Data & Content Fragments (`ui.content`)

#### Categories (`/content/dam/shopsphere/categories/`)

| ID | Title | Items |
| --- | --- | --- |
| `electronics` | Electronics | 4 |
| `fashion` | Fashion | 2 |
| `home-living` | Home & Living | 2 |
| `accessories` | Accessories | 2 |
| `sports` | Sports | 2 |

#### Product Content Fragments (`/content/dam/shopsphere/products/`)

| SKU | Title | Category | Brand | Price | Featured |
| --- | --- | --- | --- | --- | --- |
| `SS-EL-101` | AeroSound Pro ANC Headphones | `electronics` | AeroAudio | `$249.99` | Yes |
| `SS-EL-102` | PulseWatch Ultra 2 Smartwatch | `electronics` | PulseTech | `$329.00` | Yes |
| `SS-EL-103` | Lumina 4K OLED Portable Display | `electronics` | Lumina | `$449.00` | No |
| `SS-EL-104` | KeyForge Tactile Mechanical Keyboard | `electronics` | KeyForge | `$139.00` | No |
| `SS-FA-201` | Nordic Merino Wool Overcoat | `fashion` | Nordic Atelier | `$189.00` | Yes |
| `SS-FA-202` | Urban Tech-Shell Weather Jacket | `fashion` | Nordic Atelier | `$149.50` | No |
| `SS-HL-301` | BaristaPro Espresso Machine | `home-living` | CremaWorks | `$399.00` | Yes |
| `SS-HL-302` | AuraSmart Ambient Desk Lamp | `home-living` | AuraHome | `$89.00` | No |
| `SS-AC-401` | Nomad Full-Grain Leather Backpack | `accessories` | Nomad Carry | `$165.00` | No |
| `SS-AC-402` | Titan MagSafe Carbon Wallet | `accessories` | Nomad Carry | `$54.00` | No |
| `SS-SP-501` | Velocity Carbon Running Shoes | `sports` | VeloStride | `$159.00` | No |
| `SS-SP-502` | HydroFlow Insulated Smart Bottle | `sports` | VeloStride | `$45.00` | No |

All 19 local SVG graphics live under `/content/dam/shopsphere/images/`.

---

## 6. How to Start, Build, Deploy, and Use ShopSphere

### Step 1 — Start / Check / Stop AEM Author & Publish

From `C:\Users\vishnu vardhan reddy\Desktop\AEM`:

```bat
:: Check status of Author (4502) and Publish (4503)
status-all.bat

:: Start both instances
start-all.bat

:: Stop both instances
stop-all.bat
```

### Step 2 — Build & Deploy ShopSphere

Use the included batch script or Maven directly:

```bat
:: One-click build + unit tests + deploy to Author (4502) and Publish (4503)
deploy-shopsphere.bat
```

Or run Maven commands inside `C:\Users\vishnu vardhan reddy\Desktop\AEM\shopsphere` (ensure JDK 17 is first on `PATH`):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:PATH = "C:\Program Files\Java\jdk-17\bin;" + $env:PATH
cd "C:\Users\vishnu vardhan reddy\Desktop\AEM\shopsphere"

# Build all 11 modules + run unit tests + HTL + FileVault + AEM Analyser
mvn clean install

# Run only core unit tests (JUnit 5 + Mockito + AEM Mocks)
mvn test -pl core

# Deploy to AEM Author (4502)
mvn clean install -PautoInstallSinglePackage

# Deploy to AEM Publish (4503)
mvn install -PautoInstallSinglePackagePublish -DskipTests -pl all

# Fast frontend build (ui.frontend)
cd ui.frontend
npm run prod
```

### Step 3 — Walk Through Every Feature End-to-End

1. **Browse & Filter Catalog:** Open http://localhost:4503/content/shopsphere/us/en.html, navigate via **Products** or **Categories**, filter by keyword/category, or sort by price/rating.
2. **Product Details & Variants:** Click any product (or open `?sku=SS-EL-101`), switch color/size variants, adjust quantity, and click **Add to Shopping Cart**.
3. **Cart, Promo Codes & Checkout:** Open http://localhost:4503/content/shopsphere/us/en/cart.html, test promo codes `WELCOME15`, `SAVE10`, or `FREESHIP`, fill shipping fields, and click **Place Order Now**. Inspect the generated `ORD-...` node in CRXDE Lite under `/var/shopsphere/orders` (showing `status=CONFIRMED`, `workflowStatus=REVIEWED`, `assignedTeam=Order Fulfillment`).
4. **Contact Us + AEM Workflow:** Open http://localhost:4503/content/shopsphere/us/en/contact-us.html, submit an inquiry, and inspect `/var/shopsphere/inquiries/INQ-...` in CRXDE Lite or check Workflow Instances on Author (`http://localhost:4502/libs/cq/workflow/admin/console/content/instances.html`).
5. **Customer Registration & Login:** Open http://localhost:4503/content/shopsphere/us/en/register.html, create an account (minimum 6-character password), confirm the header updates to `Hi, <FirstName>`, sign out from the account menu, and sign back in on `/login.html`. Inspect created customer nodes under `/home/users/shopsphere` in CRXDE Lite.
6. **Authoring in AEM:** Open http://localhost:4502/editor.html/content/shopsphere/us/en.html, drag components from **ShopSphere - Content**, edit properties via Touch UI dialogs, or edit Content Fragments under `/content/dam/shopsphere/products`.

---

## 7. Testing & Verification Record

- **Unit Tests (`mvn test -pl core`):** `22` tests passed, `0` failures, `0` errors (`ProductCatalogServiceImplTest`, `CartOrderServiceImplTest`, `ContactInquiryServiceImplTest`, `CustomerAuthServiceImplTest`, `InquiryReviewWorkflowProcessTest`, `ShopSphereServletsTest`, `ShopSphereModelsTest`, and base archetype tests).
- **Full Reactor (`mvn clean install`):** All 11 modules (`shopsphere`, `core`, `ui.frontend`, `ui.apps.structure`, `ui.apps`, `ui.content`, `ui.config`, `all`, `it.tests`, `dispatcher`, `ui.tests`) succeeded.
- **Dispatcher Validation:** `..\dispatcher-tools\bin\validator.exe full dispatcher\src` passed with `No issues found` (note: Windows uses regular file copies for `default.vhost` / `default.farm` in `enabled_*` due to Windows symlink privilege limits).
- **Live Servlet API Checks (Publish `4503`):**
  - `GET http://localhost:4503/bin/shopsphere/products` -> `total=12`, `categories=5`
  - `GET http://localhost:4503/bin/shopsphere/products?sku=SS-EL-101` -> `AeroSound Pro ANC Headphones`, `4` related items
  - `POST http://localhost:4503/bin/shopsphere/cart` (`calculate` + `checkout`) -> returns authoritative totals and creates `/var/shopsphere/orders/ORD-...`
  - `POST http://localhost:4503/bin/shopsphere/contact` -> creates `/var/shopsphere/inquiries/INQ-...` and runs `shopsphere-inquiry-review` workflow
  - `POST / GET http://localhost:4503/bin/shopsphere/auth` -> registers user in `/home/users/shopsphere`, validates credentials via Oak `SlingRepository`, and sets/verifies `shopsphere_session` cookie.

---

## 8. Troubleshooting Tips

- **Calling `POST /bin/shopsphere/*` from Postman or PowerShell/curl:** Apache Sling `ReferrerFilter` rejects `POST` requests without a matching same-origin `Origin` / `Referer` header. Browser Fetch calls attach these automatically; when testing from CLI scripts, pass `-H "Origin: http://localhost:4503"` and `-H "Referer: http://localhost:4503/content/shopsphere/us/en/cart.html"`.
- **Java command hangs on Windows:** Ensure `JAVA_HOME=C:\Program Files\Java\jdk-17` and `C:\Program Files\Java\jdk-17\bin` comes before `Oracle\Java\javapath` in `PATH`.
- **Logs:** Check `crx-quickstart\logs\shopsphere.log` (Author) and `publish\crx-quickstart\logs\shopsphere.log` (Publish) for ShopSphere service, servlet, and workflow logs.
