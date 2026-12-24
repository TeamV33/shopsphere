import { addToCart } from './cart-store';

export function initProductDetail(): void {
    const root = document.querySelector('[data-ss-pdp="true"]') as HTMLElement | null;
    if (!root) {
        return;
    }

    const variantButtons = root.querySelectorAll('.js-ss-variant-btn');
    const qtyInput = root.querySelector('.js-ss-pdp-qty') as HTMLInputElement | null;
    const decBtn = root.querySelector('.js-ss-qty-dec') as HTMLButtonElement | null;
    const incBtn = root.querySelector('.js-ss-qty-inc') as HTMLButtonElement | null;
    const addBtn = root.querySelector('.js-ss-pdp-add') as HTMLButtonElement | null;

    let selectedVariant = addBtn ? (addBtn.dataset.defaultVariant || 'Standard') : 'Standard';

    variantButtons.forEach((btn) => {
        btn.addEventListener('click', () => {
            variantButtons.forEach((b) => {
                b.classList.remove('btn-dark', 'active');
                b.classList.add('btn-outline-secondary');
            });
            btn.classList.remove('btn-outline-secondary');
            btn.classList.add('btn-dark', 'active');
            selectedVariant = (btn as HTMLElement).dataset.variant || selectedVariant;
        });
    });

    function clampQty(next: number): number {
        const max = qtyInput && qtyInput.max ? Number(qtyInput.max) : 99;
        return Math.max(1, Math.min(max, next));
    }

    if (decBtn && qtyInput) {
        decBtn.addEventListener('click', () => {
            qtyInput.value = String(clampQty((Number(qtyInput.value) || 1) - 1));
        });
    }

    if (incBtn && qtyInput) {
        incBtn.addEventListener('click', () => {
            qtyInput.value = String(clampQty((Number(qtyInput.value) || 1) + 1));
        });
    }

    if (addBtn) {
        addBtn.addEventListener('click', () => {
            const sku = addBtn.dataset.sku || '';
            if (!sku) {
                return;
            }
            const qty = qtyInput ? clampQty(Number(qtyInput.value) || 1) : 1;
            addToCart({
                sku,
                title: addBtn.dataset.title || sku,
                price: Number(addBtn.dataset.price || 0),
                imagePath: addBtn.dataset.image || '',
                variant: selectedVariant,
                quantity: qty
            });
        });
    }
}
