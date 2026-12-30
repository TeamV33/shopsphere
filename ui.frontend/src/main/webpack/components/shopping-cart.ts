import { apiPost, escapeHtml } from './api-client';
import {
    CartEntry,
    clearCart,
    getCartItems,
    removeCartItem,
    updateCartItemQuantity
} from './cart-store';
import { refreshOrdersViews } from './orders-view';

interface CartSummaryItem {
    sku: string;
    title: string;
    formattedPrice: string;
    quantity: number;
    variant: string;
    formattedLineTotal: string;
    imagePath: string;
}

interface CartSummary {
    items: CartSummaryItem[];
    itemCount: number;
    subtotal: number;
    discountAmount?: number;
    formattedSubtotal: string;
    discountCode: string;
    formattedDiscountAmount: string;
    formattedShipping: string;
    formattedTax: string;
    formattedTotal: string;
    freeShippingRemaining: number;
    formattedFreeShippingRemaining: string;
    promoMessage: string;
}

interface CartApiResponse {
    success: boolean;
    orderId?: string;
    workflowStarted?: boolean;
    message?: string;
    summary: CartSummary;
}

export function initShoppingCart(): void {
    const root = document.querySelector('[data-ss-cart-page="true"]') as HTMLElement | null;
    if (!root) {
        return;
    }

    const apiUrl = root.dataset.apiUrl || '/bin/shopsphere/cart';
    const pdpBase = root.dataset.pdpBase || '/content/shopsphere/us/en/product-details.html';
    const freeThreshold = Number(root.dataset.freeShipping || 1999) || 1999;
    const emptyBox = root.querySelector('.js-ss-cart-empty') as HTMLElement | null;
    const contentBox = root.querySelector('.js-ss-cart-content') as HTMLElement | null;
    const itemsList = root.querySelector('.js-ss-cart-items') as HTMLElement | null;
    const countEl = root.querySelector('.js-ss-cart-count') as HTMLElement | null;
    const clearBtn = root.querySelector('.js-ss-cart-clear') as HTMLButtonElement | null;
    const promoInput = root.querySelector('.js-ss-promo-input') as HTMLInputElement | null;
    const promoBtn = root.querySelector('.js-ss-promo-btn') as HTMLButtonElement | null;
    const promoMsg = root.querySelector('.js-ss-promo-msg') as HTMLElement | null;
    const subtotalEl = root.querySelector('.js-ss-sum-subtotal') as HTMLElement | null;
    const discountEl = root.querySelector('.js-ss-sum-discount') as HTMLElement | null;
    const shippingEl = root.querySelector('.js-ss-sum-shipping') as HTMLElement | null;
    const taxEl = root.querySelector('.js-ss-sum-tax') as HTMLElement | null;
    const totalEl = root.querySelector('.js-ss-sum-total') as HTMLElement | null;
    const freeShipEl = root.querySelector('.js-ss-free-ship-note') as HTMLElement | null;
    const progressEl = root.querySelector('.js-ss-ship-progress-bar') as HTMLElement | null;
    const checkoutForm = root.querySelector('.js-ss-checkout-form') as HTMLFormElement | null;
    const checkoutErr = root.querySelector('.js-ss-checkout-error') as HTMLElement | null;
    const orderBox = root.querySelector('.js-ss-order-confirmation') as HTMLElement | null;
    const orderIdEl = root.querySelector('.js-ss-order-id') as HTMLElement | null;
    const orderMsgEl = root.querySelector('.js-ss-order-message') as HTMLElement | null;
    const orderWfEl = root.querySelector('.js-ss-order-workflow') as HTMLElement | null;

    let activePromo = '';

    function renderSummary(summary: CartSummary): void {
        if (countEl) {
            countEl.textContent = String(summary.itemCount);
        }
        if (subtotalEl) {
            subtotalEl.textContent = summary.formattedSubtotal;
        }
        if (discountEl) {
            discountEl.textContent = `-${summary.formattedDiscountAmount}`;
        }
        if (shippingEl) {
            shippingEl.textContent = summary.formattedShipping;
        }
        if (taxEl) {
            taxEl.textContent = summary.formattedTax;
        }
        if (totalEl) {
            totalEl.textContent = summary.formattedTotal;
        }
        if (promoMsg) {
            promoMsg.textContent = summary.promoMessage || '';
        }
        const netAmount = Math.max(0, Number(summary.subtotal || 0) - Number(summary.discountAmount || 0));
        const unlocked = summary.freeShippingRemaining <= 0;
        const pct = unlocked ? 100 : Math.min(100, Math.max(0, Math.round((netAmount / freeThreshold) * 100)));
        if (progressEl) {
            progressEl.style.width = `${pct}%`;
            progressEl.parentElement?.setAttribute('aria-valuenow', String(pct));
            progressEl.classList.toggle('bg-success', unlocked);
        }
        if (freeShipEl) {
            freeShipEl.textContent = unlocked
                ? 'You unlocked FREE pan-India express shipping!'
                : `Add ${summary.formattedFreeShippingRemaining} more for FREE express shipping.`;
        }

        if (itemsList) {
            itemsList.innerHTML = summary.items.map((item) => {
                const detailUrl = `${pdpBase}?sku=${encodeURIComponent(item.sku)}`;
                return `
                <div class="list-group-item p-3 p-md-4">
                    <div class="row align-items-center g-3">
                        <div class="col-auto">
                            <img src="${escapeHtml(item.imagePath)}" alt="${escapeHtml(item.title)}"
                                 class="ss-cart-item-img"/>
                        </div>
                        <div class="col">
                            <a href="${escapeHtml(detailUrl)}" class="fw-bold text-dark text-decoration-none d-block">
                                ${escapeHtml(item.title)}
                            </a>
                            <div class="small text-muted">
                                SKU: ${escapeHtml(item.sku)} &bull; Option: ${escapeHtml(item.variant)}
                            </div>
                            <div class="small text-primary fw-semibold">${escapeHtml(item.formattedPrice)} each</div>
                        </div>
                        <div class="col-auto">
                            <div class="input-group input-group-sm ss-qty-stepper">
                                <button type="button" class="btn btn-outline-secondary js-ss-cart-dec"
                                        data-sku="${escapeHtml(item.sku)}"
                                        data-variant="${escapeHtml(item.variant)}"
                                        data-qty="${item.quantity}">-</button>
                                <span class="form-control text-center bg-white">${item.quantity}</span>
                                <button type="button" class="btn btn-outline-secondary js-ss-cart-inc"
                                        data-sku="${escapeHtml(item.sku)}"
                                        data-variant="${escapeHtml(item.variant)}"
                                        data-qty="${item.quantity}">+</button>
                            </div>
                        </div>
                        <div class="col-auto text-end">
                            <div class="fw-bold">${escapeHtml(item.formattedLineTotal)}</div>
                            <button type="button" class="btn btn-link btn-sm text-danger p-0 js-ss-cart-remove"
                                    data-sku="${escapeHtml(item.sku)}"
                                    data-variant="${escapeHtml(item.variant)}">Remove</button>
                        </div>
                    </div>
                </div>`;
            }).join('');
        }
    }

    async function refreshCart(): Promise<void> {
        const localItems: CartEntry[] = getCartItems();
        if (localItems.length === 0) {
            if (emptyBox) {
                emptyBox.classList.remove('d-none');
            }
            if (contentBox) {
                contentBox.classList.add('d-none');
            }
            return;
        }
        if (emptyBox) {
            emptyBox.classList.add('d-none');
        }
        if (contentBox) {
            contentBox.classList.remove('d-none');
        }

        const { data } = await apiPost<CartApiResponse>(apiUrl, {
            action: 'calculate',
            promoCode: activePromo,
            items: localItems.map((i) => ({ sku: i.sku, quantity: i.quantity, variant: i.variant }))
        });
        if (data && data.summary) {
            renderSummary(data.summary);
        }
    }

    if (itemsList) {
        itemsList.addEventListener('click', (e) => {
            const target = e.target as HTMLElement | null;
            if (!target) {
                return;
            }
            const dec = target.closest('.js-ss-cart-dec') as HTMLElement | null;
            if (dec) {
                const qty = Number(dec.dataset.qty || 1) - 1;
                updateCartItemQuantity(dec.dataset.sku || '', dec.dataset.variant || 'Standard', qty);
                refreshCart().catch(() => undefined);
                return;
            }
            const inc = target.closest('.js-ss-cart-inc') as HTMLElement | null;
            if (inc) {
                const qty = Number(inc.dataset.qty || 1) + 1;
                updateCartItemQuantity(inc.dataset.sku || '', inc.dataset.variant || 'Standard', qty);
                refreshCart().catch(() => undefined);
                return;
            }
            const rem = target.closest('.js-ss-cart-remove') as HTMLElement | null;
            if (rem) {
                removeCartItem(rem.dataset.sku || '', rem.dataset.variant || 'Standard');
                refreshCart().catch(() => undefined);
            }
        });
    }

    if (clearBtn) {
        clearBtn.addEventListener('click', () => {
            clearCart();
            refreshCart().catch(() => undefined);
        });
    }

    if (promoBtn && promoInput) {
        promoBtn.addEventListener('click', () => {
            activePromo = promoInput.value.trim();
            refreshCart().catch(() => undefined);
        });
    }

    if (checkoutForm) {
        checkoutForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            if (checkoutErr) {
                checkoutErr.classList.add('d-none');
            }
            const formData = new FormData(checkoutForm);
            const shipping = {
                fullName: String(formData.get('fullName') || ''),
                email: String(formData.get('email') || ''),
                address: String(formData.get('address') || ''),
                city: String(formData.get('city') || ''),
                postalCode: String(formData.get('postalCode') || ''),
                paymentMethod: String(formData.get('paymentMethod') || 'UPI (GPay / PhonePe)')
            };
            const items = getCartItems().map((i) => ({ sku: i.sku, quantity: i.quantity, variant: i.variant }));
            const { data } = await apiPost<CartApiResponse>(apiUrl, {
                action: 'checkout',
                promoCode: activePromo,
                items,
                shipping
            });
            if (data && data.success) {
                clearCart();
                await refreshCart();
                if (orderBox) {
                    orderBox.classList.remove('d-none');
                }
                if (orderIdEl) {
                    orderIdEl.textContent = data.orderId || '';
                }
                if (orderMsgEl) {
                    orderMsgEl.textContent = `${data.message || 'Order placed!'} Total charged: `
                        + `${data.summary ? data.summary.formattedTotal : ''}`;
                }
                if (orderWfEl) {
                    orderWfEl.textContent = data.workflowStarted ? 'Confirmed & Saved' : 'Confirmed';
                }
                checkoutForm.reset();
                refreshOrdersViews().catch(() => undefined);
            } else if (checkoutErr) {
                checkoutErr.textContent = (data && data.message) || 'Please verify your shipping details.';
                checkoutErr.classList.remove('d-none');
            }
        });
    }

    window.addEventListener('shopsphere:cart-updated', () => {
        refreshCart().catch(() => undefined);
    });
    refreshCart().catch(() => undefined);
}
