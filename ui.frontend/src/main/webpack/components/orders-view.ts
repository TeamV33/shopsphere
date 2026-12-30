import { escapeHtml } from './api-client';

interface OrderLineItem {
    sku?: string;
    title?: string;
    variant?: string;
    quantity?: number;
    formattedLineTotal?: string;
    formattedPrice?: string;
}

interface OrderRecord {
    orderId: string;
    customerName?: string;
    city?: string;
    postalCode?: string;
    paymentMethod?: string;
    promoCode?: string;
    itemCount: number;
    formattedTotal: string;
    status: string;
    createdAt: string;
    items?: OrderLineItem[];
}

interface OrdersApiResponse {
    authenticated: boolean;
    orders?: OrderRecord[];
    message?: string;
}

function formatDate(iso: string): string {
    try {
        return new Date(iso).toLocaleString('en-IN', {
            dateStyle: 'medium',
            timeStyle: 'short'
        });
    } catch (e) {
        return iso;
    }
}

function renderOrdersHtml(orders: OrderRecord[]): string {
    if (!orders.length) {
        return `<div class="card border-0 bg-light rounded-4 p-4 text-center">`
            + `<p class="fw-semibold mb-1">No orders placed yet</p>`
            + `<p class="text-muted small mb-0">Orders placed while signed in appear here automatically.</p>`
            + `</div>`;
    }

    return `<div class="d-grid gap-3">${orders.map((order) => {
        const items = Array.isArray(order.items) ? order.items : [];
        const itemsHtml = items.map((it) => `
            <div class="d-flex justify-content-between align-items-center small py-1 border-bottom border-light">
                <span>
                    <strong>${escapeHtml(it.title || it.sku)}</strong>
                    <span class="text-muted">(${escapeHtml(it.variant || 'Standard')}) &times; ${Number(it.quantity || 1)}</span>
                </span>
                <span class="fw-semibold">${escapeHtml(it.formattedLineTotal || it.formattedPrice || '')}</span>
            </div>`).join('');

        return `
        <div class="card border shadow-sm rounded-4 p-3 p-md-4 bg-white">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pb-2 mb-2 border-bottom">
                <div>
                    <code class="fw-bold text-primary fs-6">${escapeHtml(order.orderId)}</code>
                    <div class="small text-muted">${escapeHtml(formatDate(order.createdAt))}</div>
                </div>
                <div class="text-end">
                    <span class="badge bg-success-subtle text-success me-1">${escapeHtml(order.status)}</span>
                    <span class="badge bg-light text-dark border">${escapeHtml(order.paymentMethod || 'UPI')}</span>
                    <div class="fs-5 fw-bold text-dark mt-1">${escapeHtml(order.formattedTotal)}</div>
                </div>
            </div>
            ${itemsHtml}
            <div class="d-flex flex-wrap justify-content-between align-items-center small text-muted mt-2 pt-1">
                <span>Items: ${Number(order.itemCount || items.length)}</span>
                <span>Ship to: ${escapeHtml(order.city || 'India')} ${escapeHtml(order.postalCode || '')}</span>
            </div>
        </div>`;
    }).join('')}</div>`;
}

export async function refreshOrdersViews(): Promise<void> {
    const modalBody = document.querySelector('.js-ss-orders-body') as HTMLElement | null;
    const cartOrdersBox = document.querySelector('.js-ss-cart-orders') as HTMLElement | null;
    if (!modalBody && !cartOrdersBox) {
        return;
    }

    const header = document.querySelector('[data-ss-header="true"]') as HTMLElement | null;
    const loginUrl = (header && header.dataset.loginUrl) || '/content/shopsphere/us/en/login.html';
    const endpoint = (header && header.dataset.ordersEndpoint) || '/bin/shopsphere/orders';

    try {
        const res = await fetch(endpoint, {
            method: 'GET',
            credentials: 'same-origin',
            headers: { Accept: 'application/json' }
        });
        const data = await res.json() as OrdersApiResponse;
        if (res.status === 401 || !data.authenticated) {
            const guestHtml = `<div class="card border-0 bg-light rounded-4 p-4 text-center small text-muted">`
                + `<a href="${escapeHtml(loginUrl)}" class="fw-semibold text-decoration-none">Sign in</a> `
                + `to view your saved order history across devices.`
                + `</div>`;
            if (modalBody) {
                modalBody.innerHTML = guestHtml;
            }
            if (cartOrdersBox) {
                cartOrdersBox.innerHTML = guestHtml;
            }
            return;
        }

        const html = renderOrdersHtml(data.orders || []);
        if (modalBody) {
            modalBody.innerHTML = html;
        }
        if (cartOrdersBox) {
            cartOrdersBox.innerHTML = html;
        }
    } catch (e) {
        if (modalBody) {
            modalBody.innerHTML = `<div class="alert alert-warning small mb-0">Unable to load order history right now.</div>`;
        }
    }
}

export function initOrdersView(): void {
    const modalEl = document.getElementById('ssOrdersModal');
    if (modalEl) {
        modalEl.addEventListener('show.bs.modal', () => {
            refreshOrdersViews().catch(() => undefined);
        });
    }
    if (document.querySelector('.js-ss-cart-orders')) {
        refreshOrdersViews().catch(() => undefined);
    }
}
