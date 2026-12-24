import { escapeHtml } from './api-client';

export interface CartEntry {
    sku: string;
    title: string;
    price: number;
    imagePath: string;
    variant: string;
    quantity: number;
}

const STORAGE_KEY = 'shopsphere_cart_v1';

export function getCartItems(): CartEntry[] {
    try {
        const raw = window.localStorage.getItem(STORAGE_KEY);
        if (!raw) {
            return [];
        }
        const parsed = JSON.parse(raw);
        return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
        return [];
    }
}

export function saveCartItems(items: CartEntry[]): void {
    try {
        window.localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
    } catch (e) {
        // Ignore storage quota errors
    }
    syncCartBadges(items);
    window.dispatchEvent(new CustomEvent('shopsphere:cart-updated', { detail: items }));
}

export function getTotalCartCount(items: CartEntry[] = getCartItems()): number {
    return items.reduce((sum, item) => sum + Math.max(1, Number(item.quantity) || 1), 0);
}

export function syncCartBadges(items: CartEntry[] = getCartItems()): void {
    const total = getTotalCartCount(items);
    document.querySelectorAll('.js-ss-cart-badge').forEach((el) => {
        el.textContent = String(total);
    });
}

export function addToCart(entry: CartEntry): void {
    const items = getCartItems();
    const safeVariant = entry.variant || 'Standard';
    const qtyToAdd = Math.max(1, Number(entry.quantity) || 1);
    const existing = items.find(
        (i) => i.sku.toUpperCase() === entry.sku.toUpperCase()
            && (i.variant || 'Standard').toLowerCase() === safeVariant.toLowerCase()
    );
    if (existing) {
        existing.quantity += qtyToAdd;
    } else {
        items.push({
            sku: entry.sku,
            title: entry.title,
            price: Number(entry.price) || 0,
            imagePath: entry.imagePath || '',
            variant: safeVariant,
            quantity: qtyToAdd
        });
    }
    saveCartItems(items);
    showCartToast(`${entry.title} added to cart (${qtyToAdd})`);
}

export function updateCartItemQuantity(sku: string, variant: string, quantity: number): void {
    const items = getCartItems();
    const next = items
        .map((item) => {
            if (item.sku === sku && (item.variant || 'Standard') === (variant || 'Standard')) {
                return { ...item, quantity };
            }
            return item;
        })
        .filter((item) => item.quantity > 0);
    saveCartItems(next);
}

export function removeCartItem(sku: string, variant: string): void {
    const items = getCartItems().filter(
        (item) => !(item.sku === sku && (item.variant || 'Standard') === (variant || 'Standard'))
    );
    saveCartItems(items);
}

export function clearCart(): void {
    saveCartItems([]);
}

export function showCartToast(message: string): void {
    let container = document.querySelector('.ss-toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'ss-toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = 'alert alert-dark shadow-lg border-0 d-flex align-items-center gap-3 mb-2 py-2 px-3';
    toast.setAttribute('role', 'status');
    toast.innerHTML = `<span class="badge bg-primary">Cart</span>`
        + `<span class="small fw-semibold">${escapeHtml(message)}</span>`;
    container.appendChild(toast);
    window.setTimeout(() => {
        toast.remove();
    }, 2800);
}

export function initGlobalCartListeners(): void {
    syncCartBadges();
    document.addEventListener('click', (event) => {
        const target = event.target as HTMLElement | null;
        if (!target) {
            return;
        }
        const btn = target.closest('.js-ss-add-to-cart') as HTMLElement | null;
        if (!btn) {
            return;
        }
        const sku = btn.dataset.sku || '';
        if (!sku) {
            return;
        }
        addToCart({
            sku,
            title: btn.dataset.title || sku,
            price: Number(btn.dataset.price || 0),
            imagePath: btn.dataset.image || '',
            variant: btn.dataset.variant || 'Standard',
            quantity: 1
        });
    });
}
