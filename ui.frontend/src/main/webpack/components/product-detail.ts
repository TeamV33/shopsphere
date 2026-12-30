import { apiGet, apiPost, escapeHtml } from './api-client';
import { addToCart } from './cart-store';

interface ReviewEntry {
    reviewId?: string;
    authorName: string;
    rating: number;
    title?: string;
    comment: string;
    verified?: boolean;
    createdAt?: string;
}

interface ReviewResponse {
    success?: boolean;
    message?: string;
    sku?: string;
    averageRating?: number;
    totalReviews?: number;
    breakdown?: Record<string, number>;
    reviews?: ReviewEntry[];
}

function estimateIndiaDelivery(pin: string): { ok: boolean; html: string } {
    if (!/^[1-9][0-9]{5}$/.test(pin)) {
        return {
            ok: false,
            html: `<span class="text-danger fw-semibold">Enter a valid 6-digit Indian PIN code (e.g. 560001).</span>`
        };
    }
    const prefix3 = pin.slice(0, 3);
    const expressMetros: Record<string, string> = {
        '560': 'Bengaluru',
        '400': 'Mumbai',
        '411': 'Pune',
        '110': 'New Delhi',
        '500': 'Hyderabad',
        '600': 'Chennai',
        '700': 'Kolkata'
    };
    const city = expressMetros[prefix3];
    if (city) {
        return {
            ok: true,
            html: `<span class="text-success fw-semibold">&#10003; Express 1-2 Day Delivery to ${escapeHtml(city)} (${escapeHtml(pin)})</span> `
                + `<span class="text-muted">&bull; Cash on Delivery &amp; UPI available</span>`
        };
    }
    return {
        ok: true,
        html: `<span class="text-success fw-semibold">&#10003; Standard 3-5 Business Day Delivery to PIN ${escapeHtml(pin)}</span> `
            + `<span class="text-muted">&bull; Free over &#8377;1,999 &bull; COD available</span>`
    };
}

function renderReviewsSummary(data: ReviewResponse, section: HTMLElement): void {
    const avgEl = section.querySelector('.js-ss-rev-avg') as HTMLElement | null;
    const totalEl = section.querySelector('.js-ss-rev-total') as HTMLElement | null;
    const breakdownEl = section.querySelector('.js-ss-rev-breakdown') as HTMLElement | null;
    const listEl = section.querySelector('.js-ss-reviews-list') as HTMLElement | null;

    const total = Number(data.totalReviews || 0);
    if (avgEl && data.averageRating !== undefined) {
        avgEl.textContent = String(data.averageRating);
    }
    if (totalEl) {
        totalEl.textContent = String(total);
    }
    if (breakdownEl && data.breakdown) {
        breakdownEl.innerHTML = [5, 4, 3, 2, 1].map((star) => {
            const count = Number((data.breakdown && data.breakdown[String(star)]) || 0);
            const pct = total > 0 ? Math.round((count / total) * 100) : 0;
            return `
            <div class="d-flex align-items-center gap-2">
                <span class="text-nowrap fw-semibold" style="width: 44px;">${star} &#9733;</span>
                <div class="ss-rating-bar flex-grow-1">
                    <div class="ss-rating-bar__fill" style="width: ${pct}%;"></div>
                </div>
                <span class="text-muted text-end" style="width: 24px;">${count}</span>
            </div>`;
        }).join('');
    }
    if (listEl) {
        const reviews = Array.isArray(data.reviews) ? data.reviews : [];
        if (reviews.length === 0) {
            listEl.innerHTML = `<div class="card border-0 shadow-sm rounded-4 p-4 text-muted small">Be the first to review this product.</div>`;
            return;
        }
        listEl.innerHTML = reviews.map((rev) => {
            const stars = '&#9733;'.repeat(Math.max(1, Math.min(5, Number(rev.rating || 5))));
            const dateStr = rev.createdAt
                ? new Date(rev.createdAt).toLocaleDateString('en-IN', { dateStyle: 'medium' })
                : '';
            return `
            <article class="card border-0 shadow-sm rounded-4 p-4 bg-white">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <div class="d-flex align-items-center gap-2">
                        <span class="text-warning fw-bold">${stars}</span>
                        <span class="badge bg-success-subtle text-success">Verified Buyer</span>
                    </div>
                    <small class="text-muted">${escapeHtml(dateStr)}</small>
                </div>
                <h4 class="h6 fw-bold mb-1">${escapeHtml(rev.title || 'Customer Review')}</h4>
                <p class="small text-secondary mb-2">${escapeHtml(rev.comment)}</p>
                <div class="small text-muted fw-semibold">&mdash; ${escapeHtml(rev.authorName)}</div>
            </article>`;
        }).join('');
    }
}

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

    const pinInput = root.querySelector('.js-ss-pincode-input') as HTMLInputElement | null;
    const pinBtn = root.querySelector('.js-ss-pincode-check') as HTMLButtonElement | null;
    const pinResult = root.querySelector('.js-ss-pincode-result') as HTMLElement | null;
    if (pinBtn && pinInput && pinResult) {
        const runPinCheck = () => {
            const res = estimateIndiaDelivery(pinInput.value.trim());
            pinResult.innerHTML = res.html;
        };
        pinBtn.addEventListener('click', runPinCheck);
        pinInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') {
                e.preventDefault();
                runPinCheck();
            }
        });
    }

    const reviewsSection = root.querySelector('[data-ss-reviews="true"]') as HTMLElement | null;
    const reviewsApi = root.dataset.reviewsApi || '/bin/shopsphere/reviews';
    if (reviewsSection) {
        const currentSku = new URLSearchParams(window.location.search).get('sku')
            || reviewsSection.dataset.sku
            || '';
        if (currentSku) {
            apiGet<ReviewResponse>(`${reviewsApi}?sku=${encodeURIComponent(currentSku)}`)
                .then((data) => renderReviewsSummary(data, reviewsSection))
                .catch(() => undefined);
        }

        const revForm = reviewsSection.querySelector('.js-ss-review-form') as HTMLFormElement | null;
        const revErr = reviewsSection.querySelector('.js-ss-review-error') as HTMLElement | null;
        const revOk = reviewsSection.querySelector('.js-ss-review-success') as HTMLElement | null;
        const revBtn = reviewsSection.querySelector('.js-ss-review-submit') as HTMLButtonElement | null;
        if (revForm) {
            revForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                if (revErr) revErr.classList.add('d-none');
                if (revOk) revOk.classList.add('d-none');
                if (revBtn) revBtn.disabled = true;

                const fd = new FormData(revForm);
                const activeSku = new URLSearchParams(window.location.search).get('sku')
                    || reviewsSection.dataset.sku
                    || currentSku;
                try {
                    const { data } = await apiPost<ReviewResponse>(reviewsApi, {
                        sku: activeSku,
                        authorName: String(fd.get('authorName') || ''),
                        rating: Number(fd.get('rating') || 5),
                        title: String(fd.get('title') || ''),
                        comment: String(fd.get('comment') || '')
                    });
                    if (data && data.success) {
                        renderReviewsSummary(data, reviewsSection);
                        revForm.reset();
                        if (revOk) {
                            revOk.textContent = data.message || 'Review posted!';
                            revOk.classList.remove('d-none');
                        }
                    } else if (revErr) {
                        revErr.textContent = (data && data.message) || 'Please complete your name and review.';
                        revErr.classList.remove('d-none');
                    }
                } catch (err) {
                    if (revErr) {
                        revErr.textContent = 'Unable to submit review right now.';
                        revErr.classList.remove('d-none');
                    }
                } finally {
                    if (revBtn) revBtn.disabled = false;
                }
            });
        }
    }
}
