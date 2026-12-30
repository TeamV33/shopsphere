import { escapeHtml } from './api-client';
import { isWishlisted } from './wishlist-store';

export interface ProductPayload {
    sku: string;
    title: string;
    category: string;
    brand: string;
    price: number;
    formattedPrice: string;
    formattedOriginalPrice?: string;
    discountPercent?: number;
    rating: number;
    reviewCount: number;
    inStock: boolean;
    shortDescription: string;
    imagePath: string;
    badge?: string;
    defaultVariant?: string;
}

export function renderProductCardColumn(product: ProductPayload, pdpBase: string): string {
    const detailUrl = `${pdpBase}?sku=${encodeURIComponent(product.sku)}`;
    const badgeHtml = product.badge
        ? `<span class="badge ss-product-card__badge">${escapeHtml(product.badge)}</span>`
        : '';
    const discountHtml = product.discountPercent && product.discountPercent > 0
        ? `<span class="badge bg-danger">-${product.discountPercent}%</span>`
        : '';
    const origPriceHtml = product.formattedOriginalPrice
        ? `<span class="small text-muted text-decoration-line-through">`
          + `${escapeHtml(product.formattedOriginalPrice)}</span>`
        : '';
    const disabledAttr = product.inStock ? '' : 'disabled';
    const addBtnLabel = product.inStock ? 'Add to Cart' : 'Out of Stock';
    const savedClass = isWishlisted(product.sku) ? 'is-saved' : '';

    return `
    <div class="col-12 col-sm-6 col-lg-3">
        <article class="card h-100 ss-product-card border-0 shadow-sm">
            <div class="ss-product-card__media position-relative overflow-hidden bg-light">
                <a href="${escapeHtml(detailUrl)}" class="d-block text-decoration-none ss-product-card__img-link">
                    <img src="${escapeHtml(product.imagePath)}" alt="${escapeHtml(product.title)}"
                         class="card-img-top ss-product-card__img" loading="lazy"/>
                </a>
                <div class="position-absolute top-0 start-0 m-3 d-flex flex-wrap gap-1">
                    ${badgeHtml}
                    ${discountHtml}
                </div>
                <button type="button"
                        class="ss-wishlist-btn position-absolute top-0 end-0 m-3 js-ss-wishlist-toggle ${savedClass}"
                        data-sku="${escapeHtml(product.sku)}"
                        data-title="${escapeHtml(product.title)}"
                        aria-label="Save ${escapeHtml(product.title)} to wishlist">
                    <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">
                        <path d="m8 2.748-.717-.737C5.6.281 2.514.878 1.4 3.053c-.523 1.023-.641 2.5.314 4.385.92 1.815 2.834 3.989 6.286 6.357 3.452-2.368 5.365-4.542 6.286-6.357.955-1.886.838-3.362.314-4.385C13.486.878 10.4.28 8.717 2.01L8 2.748z"/>
                    </svg>
                </button>
            </div>
            <div class="card-body d-flex flex-column p-3 p-lg-4">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="ss-product-card__brand text-uppercase fw-semibold small text-primary">
                        ${escapeHtml(product.brand)}
                    </span>
                    <span class="small text-warning fw-semibold">
                        &#9733; ${product.rating} <span class="text-muted fw-normal">(${product.reviewCount})</span>
                    </span>
                </div>
                <h3 class="h6 card-title fw-bold mb-2 ss-product-card__title">
                    <a href="${escapeHtml(detailUrl)}" class="text-decoration-none text-dark">
                        ${escapeHtml(product.title)}
                    </a>
                </h3>
                <p class="card-text text-muted small mb-3 flex-grow-1 ss-product-card__desc">
                    ${escapeHtml(product.shortDescription)}
                </p>
                <div class="d-flex align-items-baseline gap-2 mb-3">
                    <span class="fs-5 fw-bold text-dark">${escapeHtml(product.formattedPrice)}</span>
                    ${origPriceHtml}
                </div>
                <div class="d-flex gap-2 mt-auto">
                    <button type="button"
                            class="btn btn-primary btn-sm flex-grow-1 fw-semibold js-ss-add-to-cart"
                            data-sku="${escapeHtml(product.sku)}"
                            data-title="${escapeHtml(product.title)}"
                            data-price="${product.price}"
                            data-image="${escapeHtml(product.imagePath)}"
                            data-variant="${escapeHtml(product.defaultVariant || 'Standard')}"
                            ${disabledAttr}>
                        ${addBtnLabel}
                    </button>
                    <a href="${escapeHtml(detailUrl)}" class="btn btn-outline-secondary btn-sm fw-semibold">Details</a>
                </div>
            </div>
        </article>
    </div>`;
}
