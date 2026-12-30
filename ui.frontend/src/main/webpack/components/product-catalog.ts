import { apiGet } from './api-client';
import { ProductPayload, renderProductCardColumn } from './product-card-renderer';
import { syncWishlistButtons } from './wishlist-store';

interface ProductsApiResponse {
    total: number;
    products: ProductPayload[];
}

export function initProductCatalog(): void {
    const root = document.querySelector('[data-ss-catalog="true"]') as HTMLElement | null;
    if (!root || root.dataset.mode === 'featured') {
        return;
    }

    const apiUrl = root.dataset.apiUrl || '/bin/shopsphere/products';
    const pdpBase = root.dataset.pdpBase || '/content/shopsphere/us/en/product-details.html';
    const grid = root.querySelector('.js-ss-product-grid') as HTMLElement | null;
    const countEl = root.querySelector('.js-ss-catalog-count') as HTMLElement | null;
    const queryInput = root.querySelector('.js-ss-filter-query') as HTMLInputElement | null;
    const catSelect = root.querySelector('.js-ss-filter-category') as HTMLSelectElement | null;
    const sortSelect = root.querySelector('.js-ss-filter-sort') as HTMLSelectElement | null;
    const resetBtn = root.querySelector('.js-ss-filter-reset') as HTMLButtonElement | null;

    let timer: number | undefined;

    async function refreshCatalog(): Promise<void> {
        const params = new URLSearchParams();
        if (queryInput && queryInput.value.trim()) {
            params.set('q', queryInput.value.trim());
        }
        if (catSelect && catSelect.value && catSelect.value !== 'all') {
            params.set('category', catSelect.value);
        }
        if (sortSelect && sortSelect.value) {
            params.set('sort', sortSelect.value);
        }

        const data = await apiGet<ProductsApiResponse>(`${apiUrl}?${params.toString()}`);
        if (countEl) {
            countEl.textContent = `Showing ${data.total} products`;
        }
        if (grid) {
            if (data.products.length === 0) {
                grid.innerHTML = `<div class="col-12"><div class="alert alert-light border text-center py-5">`
                    + `<p class="fw-semibold mb-0">No products match your filter criteria.</p></div></div>`;
            } else {
                grid.innerHTML = data.products.map((p) => renderProductCardColumn(p, pdpBase)).join('');
            }
            syncWishlistButtons();
        }
    }

    if (queryInput) {
        queryInput.addEventListener('input', () => {
            window.clearTimeout(timer);
            timer = window.setTimeout(() => {
                refreshCatalog().catch(() => undefined);
            }, 250);
        });
    }

    if (catSelect) {
        catSelect.addEventListener('change', () => {
            refreshCatalog().catch(() => undefined);
        });
    }

    if (sortSelect) {
        sortSelect.addEventListener('change', () => {
            refreshCatalog().catch(() => undefined);
        });
    }

    if (resetBtn) {
        resetBtn.addEventListener('click', () => {
            if (queryInput) {
                queryInput.value = '';
            }
            if (catSelect) {
                catSelect.value = 'all';
            }
            if (sortSelect) {
                sortSelect.value = 'featured';
            }
            refreshCatalog().catch(() => undefined);
        });
    }
}
