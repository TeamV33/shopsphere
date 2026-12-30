import { initGlobalCartListeners } from './cart-store';
import { initWishlistStore } from './wishlist-store';
import { initOrdersView } from './orders-view';
import { initHeader } from './header';
import { initProductCatalog } from './product-catalog';
import { initProductDetail } from './product-detail';
import { initProductSearch } from './product-search';
import { initShoppingCart } from './shopping-cart';
import { initContactForm } from './contact-form';
import { initAuthForm } from './auth-form';

export function initShopSphere(): void {
    initGlobalCartListeners();
    initWishlistStore();
    initOrdersView();
    initHeader();
    initProductCatalog();
    initProductDetail();
    initProductSearch();
    initShoppingCart();
    initContactForm();
    initAuthForm();
}
