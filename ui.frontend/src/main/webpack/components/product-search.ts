import { apiGet, escapeHtml } from './api-client';
import { ProductPayload, renderProductCardColumn } from './product-card-renderer';
import { syncWishlistButtons } from './wishlist-store';

interface ProductsApiResponse {
    total: number;
    products: ProductPayload[];
}

export function initProductSearch(): void {
    const root = document.querySelector('[data-ss-search="true"]') as HTMLElement | null;
    if (!root) {
        return;
    }

    const apiUrl = root.dataset.apiUrl || '/bin/shopsphere/products';
    const pdpBase = root.dataset.pdpBase || '/content/shopsphere/us/en/product-details.html';
    const form = root.querySelector('.js-ss-search-form') as HTMLFormElement | null;
    const input = root.querySelector('.js-ss-search-input') as HTMLInputElement | null;
    const catSelect = root.querySelector('.js-ss-search-category') as HTMLSelectElement | null;
    const summaryEl = root.querySelector('.js-ss-search-summary') as HTMLElement | null;
    const grid = root.querySelector('.js-ss-search-grid') as HTMLElement | null;
    const emptyEl = root.querySelector('.js-ss-search-empty') as HTMLElement | null;

    async function runSearch(): Promise<void> {
        const q = input ? input.value.trim() : '';
        const cat = catSelect ? catSelect.value : 'all';
        const params = new URLSearchParams();
        if (q) {
            params.set('q', q);
        }
        if (cat && cat !== 'all') {
            params.set('category', cat);
        }

        const nextUrl = params.toString()
            ? `${window.location.pathname}?${params.toString()}`
            : window.location.pathname;
        window.history.replaceState({}, '', nextUrl);

        const data = await apiGet<ProductsApiResponse>(`${apiUrl}?${params.toString()}`);
        if (summaryEl) {
            summaryEl.innerHTML = q
                ? `Results for &ldquo;${escapeHtml(q)}&rdquo; (${data.total})`
                : `Showing ${data.total} catalog items`;
        }
        if (grid) {
            grid.innerHTML = data.products.map((p) => renderProductCardColumn(p, pdpBase)).join('');
            syncWishlistButtons();
        }
        if (emptyEl) {
            if (data.products.length === 0) {
                emptyEl.classList.remove('d-none');
            } else {
                emptyEl.classList.add('d-none');
            }
        }
    }

    if (form) {
        form.addEventListener('submit', (e) => {
            e.preventDefault();
            runSearch().catch(() => undefined);
        });
    }

    if (catSelect) {
        catSelect.addEventListener('change', () => {
            runSearch().catch(() => undefined);
        });
    }
}
