import { apiPost } from './api-client';

interface AuthApiResponse {
    success: boolean;
    message?: string;
    customer?: {
        fullName?: string;
        email?: string;
    };
}

export function initAuthForm(): void {
    const root = document.querySelector('[data-ss-auth-form="true"]') as HTMLElement | null;
    if (!root) {
        return;
    }

    const mode = root.dataset.mode || 'login';
    const apiUrl = root.dataset.apiUrl || '/bin/shopsphere/auth';
    const redirectUrl = root.dataset.redirectUrl || '/content/shopsphere/us/en.html';
    const form = root.querySelector('.js-ss-auth-form-el') as HTMLFormElement | null;
    const successEl = root.querySelector('.js-ss-auth-success') as HTMLElement | null;
    const errorEl = root.querySelector('.js-ss-auth-error') as HTMLElement | null;
    const submitBtn = root.querySelector('.js-ss-auth-submit') as HTMLButtonElement | null;

    if (!form) {
        return;
    }

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        if (successEl) {
            successEl.classList.add('d-none');
        }
        if (errorEl) {
            errorEl.classList.add('d-none');
        }
        if (submitBtn) {
            submitBtn.disabled = true;
        }

        const fd = new FormData(form);
        const payload: Record<string, unknown> = {
            action: mode,
            email: String(fd.get('email') || ''),
            password: String(fd.get('password') || '')
        };
        if (mode === 'register') {
            payload.fullName = String(fd.get('fullName') || '');
            payload.phone = String(fd.get('phone') || '');
            payload.newsletterOptIn = fd.get('newsletterOptIn') !== null;
        }

        try {
            const { data } = await apiPost<AuthApiResponse>(apiUrl, payload);
            if (data && data.success) {
                if (successEl) {
                    const who = data.customer && data.customer.fullName ? data.customer.fullName : 'Customer';
                    successEl.textContent = `${data.message || 'Success!'} Welcome, ${who}. Redirecting...`;
                    successEl.classList.remove('d-none');
                }
                window.setTimeout(() => {
                    window.location.href = redirectUrl;
                }, 900);
            } else if (errorEl) {
                errorEl.textContent = (data && data.message) || 'Authentication failed. Please try again.';
                errorEl.classList.remove('d-none');
            }
        } catch (err) {
            if (errorEl) {
                errorEl.textContent = 'Unable to reach authentication service.';
                errorEl.classList.remove('d-none');
            }
        } finally {
            if (submitBtn) {
                submitBtn.disabled = false;
            }
        }
    });
}
