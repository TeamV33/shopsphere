import { apiGet, apiPost } from './api-client';
import { syncCartBadges } from './cart-store';
import { loadWishlistFromCloud } from './wishlist-store';
import { refreshOrdersViews } from './orders-view';

interface AuthStatusResponse {
    authenticated: boolean;
    customer?: {
        fullName?: string;
        email?: string;
    };
}

export function initHeader(): void {
    const header = document.querySelector('[data-ss-header="true"]') as HTMLElement | null;
    if (!header) {
        return;
    }
    syncCartBadges();

    const authEndpoint = header.dataset.authEndpoint || '/bin/shopsphere/auth';
    const guestBtn = header.querySelector('.js-ss-auth-guest') as HTMLElement | null;
    const userBtn = header.querySelector('.js-ss-auth-user') as HTMLElement | null;
    const nameEl = header.querySelector('.js-ss-auth-name') as HTMLElement | null;
    const emailEl = header.querySelector('.js-ss-auth-email') as HTMLElement | null;
    const logoutBtn = header.querySelector('.js-ss-logout-btn') as HTMLElement | null;

    apiGet<AuthStatusResponse>(authEndpoint)
        .then((res) => {
            if (res.authenticated && res.customer) {
                if (guestBtn) {
                    guestBtn.classList.add('d-none');
                }
                if (userBtn) {
                    userBtn.classList.remove('d-none');
                }
                if (nameEl) {
                    const first = (res.customer.fullName || 'Account').split(' ')[0];
                    nameEl.textContent = `Hi, ${first}`;
                }
                if (emailEl) {
                    emailEl.textContent = res.customer.email || 'Signed in';
                }
                loadWishlistFromCloud().catch(() => undefined);
                refreshOrdersViews().catch(() => undefined);
            }
        })
        .catch(() => {
            // Keep guest sign-in button visible if offline or error
        });

    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            await apiPost(authEndpoint, { action: 'logout' });
            window.location.reload();
        });
    }
}
