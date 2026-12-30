import { apiGet, apiPost, escapeHtml } from './api-client';
import { addToCart, showCartToast } from './cart-store';

const WISHLIST_STORAGE_KEY = 'shopsphere_wishlist_v1';

interface WishlistCatalogItem {
    sku: string;
    title: string;
    brand: string;
    price: number;
    formattedPrice: string;
    imagePath: string;
    inStock: boolean;
    defaultVariant?: string;
}

interface WishlistApiResponse {
    authenticated: boolean;
    skus?: string[];
}

interface ProductsLookupResponse {
    products?: WishlistCatalogItem[];
}

let cachedCatalogMap: Record<string, WishlistCatalogItem> | null = null;
let cloudWishlistEnabled = false;

export function getWishlistSkus(): string[] {
    try {
        const raw = window.localStorage.getItem(WISHLIST_STORAGE_KEY);
        if (!raw) {
            return [];
        }
        const parsed = JSON.parse(raw);
        if (!Array.isArray(parsed)) {
            return [];
        }
        return parsed.map((s) => String(s).trim().toUpperCase()).filter(Boolean);
    } catch (e) {
        return [];
    }
}

function saveWishlistSkus(skus: string[]): void {
    const unique = Array.from(new Set(skus.map((s) => s.trim().toUpperCase()).filter(Boolean)));
    try {
        window.localStorage.setItem(WISHLIST_STORAGE_KEY, JSON.stringify(unique));
    } catch (e) {
        // Ignore storage quota errors
    }
    syncWishlistButtons(unique);
}

export function isWishlisted(sku: string): boolean {
    const clean = String(sku || '').trim().toUpperCase();
    return Boolean(clean && getWishlistSkus().includes(clean));
}

export function syncWishlistButtons(skus: string[] = getWishlistSkus()): void {
    const set = new Set(skus.map((s) => s.toUpperCase()));
    document.querySelectorAll('.js-ss-wishlist-badge').forEach((badge) => {
        badge.textContent = String(set.size);
    });
    document.querySelectorAll('.js-ss-wishlist-toggle').forEach((btn) => {
        const el = btn as HTMLElement;
        const sku = String(el.dataset.sku || '').trim().toUpperCase();
        const active = Boolean(sku && set.has(sku));
        el.classList.toggle('is-saved', active);
        if (el.classList.contains('btn-outline-danger') || el.classList.contains('btn-danger')) {
            el.classList.toggle('btn-danger', active);
            el.classList.toggle('btn-outline-danger', !active);
        }
        el.setAttribute('aria-pressed', active ? 'true' : 'false');
    });
}

async function ensureCatalogMap(): Promise<Record<string, WishlistCatalogItem>> {
    if (cachedCatalogMap) {
        return cachedCatalogMap;
    }
    const res = await apiGet<ProductsLookupResponse>('/bin/shopsphere/products');
    const map: Record<string, WishlistCatalogItem> = {};
    (res.products || []).forEach((p) => {
        if (p && p.sku) {
            map[p.sku.toUpperCase()] = p;
        }
    });
    cachedCatalogMap = map;
    return map;
}

export async function renderWishlistOffcanvas(): Promise<void> {
    const body = document.querySelector('.js-ss-wishlist-body') as HTMLElement | null;
    if (!body) {
        return;
    }
    const skus = getWishlistSkus();
    if (skus.length === 0) {
        body.innerHTML = `<div class="text-center text-muted py-5 small">`
            + `No saved items yet. Tap the heart icon on any product to bookmark it here!</div>`;
        return;
    }

    body.innerHTML = `<div class="text-center text-muted py-4 small">Loading saved items...</div>`;
    try {
        const catalog = await ensureCatalogMap();
        const header = document.querySelector('[data-ss-header="true"]') as HTMLElement | null;
        const pdpBase = (header && header.dataset.pdpBase) || '/content/shopsphere/us/en/product-details.html';
        const items = skus.map((s) => catalog[s]).filter(Boolean);

        if (items.length === 0) {
            body.innerHTML = `<div class="text-center text-muted py-5 small">No matching catalog items saved.</div>`;
            return;
        }

        body.innerHTML = items.map((item) => {
            const detailUrl = `${pdpBase}?sku=${encodeURIComponent(item.sku)}`;
            return `
            <div class="card border shadow-sm rounded-3 p-3">
                <div class="d-flex gap-3 align-items-center">
                    <img src="${escapeHtml(item.imagePath)}" alt="${escapeHtml(item.title)}"
                         style="width:64px;height:64px;object-fit:cover;" class="rounded-3 bg-light flex-shrink-0"/>
                    <div class="flex-grow-1 min-w-0">
                        <div class="small text-primary fw-semibold text-uppercase">${escapeHtml(item.brand)}</div>
                        <a href="${escapeHtml(detailUrl)}" class="fw-bold text-dark text-decoration-none d-block text-truncate">
                            ${escapeHtml(item.title)}
                        </a>
                        <div class="fw-bold small mt-1">${escapeHtml(item.formattedPrice)}</div>
                    </div>
                </div>
                <div class="d-flex gap-2 mt-3">
                    <button type="button"
                            class="btn btn-primary btn-sm flex-grow-1 fw-semibold js-ss-wishlist-move"
                            data-sku="${escapeHtml(item.sku)}"
                            ${item.inStock ? '' : 'disabled'}>
                        ${item.inStock ? 'Add to Cart' : 'Out of Stock'}
                    </button>
                    <button type="button"
                            class="btn btn-outline-secondary btn-sm js-ss-wishlist-remove"
                            data-sku="${escapeHtml(item.sku)}">
                        Remove
                    </button>
                </div>
            </div>`;
        }).join('');
    } catch (e) {
        body.innerHTML = `<div class="alert alert-warning small">Unable to load saved catalog details right now.</div>`;
    }
}

export async function loadWishlistFromCloud(): Promise<void> {
    try {
        const res = await apiGet<WishlistApiResponse>('/bin/shopsphere/wishlist');
        cloudWishlistEnabled = Boolean(res && res.authenticated);
        if (cloudWishlistEnabled) {
            const localSkus = getWishlistSkus();
            if (localSkus.length > 0) {
                const { data } = await apiPost<WishlistApiResponse>('/bin/shopsphere/wishlist', {
                    action: 'sync',
                    skus: localSkus
                });
                if (data && Array.isArray(data.skus)) {
                    saveWishlistSkus(data.skus);
                    return;
                }
            }
            if (Array.isArray(res.skus)) {
                saveWishlistSkus(res.skus);
            }
        }
    } catch (e) {
        // Keep local wishlist state silently when offline/guest
    }
}

async function toggleWishlistItem(sku: string, title?: string): Promise<void> {
    const cleanSku = sku.trim().toUpperCase();
    if (!cleanSku) {
        return;
    }
    const current = getWishlistSkus();
    const exists = current.includes(cleanSku);
    const next = exists ? current.filter((s) => s !== cleanSku) : [...current, cleanSku];
    saveWishlistSkus(next);
    showCartToast(
        exists ? `${title || cleanSku} removed from Wishlist` : `${title || cleanSku} saved to Wishlist`,
        'Saved'
    );

    const authUserVisible = Boolean(document.querySelector('.js-ss-auth-user:not(.d-none)'));
    if (!cloudWishlistEnabled && !authUserVisible) {
        return;
    }

    try {
        const { status, data } = await apiPost<WishlistApiResponse>('/bin/shopsphere/wishlist', {
            action: 'toggle',
            sku: cleanSku
        });
        if (status === 200 && data && Array.isArray(data.skus)) {
            saveWishlistSkus(data.skus);
        }
    } catch (e) {
        // Guest session remains persisted in localStorage
    }
}

export function initWishlistStore(): void {
    syncWishlistButtons();

    document.addEventListener('click', (event) => {
        const target = event.target as HTMLElement | null;
        if (!target) {
            return;
        }
        const toggleBtn = target.closest('.js-ss-wishlist-toggle') as HTMLElement | null;
        if (toggleBtn) {
            const sku = toggleBtn.dataset.sku || '';
            const title = toggleBtn.dataset.title || sku;
            toggleWishlistItem(sku, title).catch(() => undefined);
            return;
        }

        const moveBtn = target.closest('.js-ss-wishlist-move') as HTMLElement | null;
        if (moveBtn) {
            const sku = String(moveBtn.dataset.sku || '').toUpperCase();
            ensureCatalogMap().then((catalog) => {
                const item = catalog[sku];
                if (item) {
                    addToCart({
                        sku: item.sku,
                        title: item.title,
                        price: Number(item.price),
                        imagePath: item.imagePath,
                        variant: item.defaultVariant || 'Standard',
                        quantity: 1
                    });
                }
            }).catch(() => undefined);
            return;
        }

        const removeBtn = target.closest('.js-ss-wishlist-remove') as HTMLElement | null;
        if (removeBtn) {
            const sku = String(removeBtn.dataset.sku || '').toUpperCase();
            toggleWishlistItem(sku).then(() => renderWishlistOffcanvas()).catch(() => undefined);
        }
    });

    const offcanvasEl = document.getElementById('ssWishlistOffcanvas');
    if (offcanvasEl) {
        offcanvasEl.addEventListener('show.bs.offcanvas', () => {
            renderWishlistOffcanvas().catch(() => undefined);
        });
    }
}
