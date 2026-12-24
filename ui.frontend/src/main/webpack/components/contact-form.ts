import { apiPost } from './api-client';

interface ContactApiResponse {
    success: boolean;
    inquiryId?: string;
    workflowStarted?: boolean;
    message?: string;
}

export function initContactForm(): void {
    const root = document.querySelector('[data-ss-contact="true"]') as HTMLElement | null;
    if (!root) {
        return;
    }

    const apiUrl = root.dataset.apiUrl || '/bin/shopsphere/contact';
    const form = root.querySelector('.js-ss-contact-form') as HTMLFormElement | null;
    const successEl = root.querySelector('.js-ss-contact-success') as HTMLElement | null;
    const errorEl = root.querySelector('.js-ss-contact-error') as HTMLElement | null;
    const submitBtn = root.querySelector('.js-ss-contact-submit') as HTMLButtonElement | null;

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
        const payload = {
            name: String(fd.get('name') || ''),
            email: String(fd.get('email') || ''),
            subject: String(fd.get('subject') || ''),
            orderNumber: String(fd.get('orderNumber') || ''),
            message: String(fd.get('message') || '')
        };

        try {
            const { data } = await apiPost<ContactApiResponse>(apiUrl, payload);
            if (data && data.success) {
                if (successEl) {
                    const wfText = data.workflowStarted ? 'AEM Review Workflow started' : 'Saved to JCR queue';
                    successEl.textContent = `${data.message || 'Submitted!'} Reference: ${data.inquiryId} (${wfText}).`;
                    successEl.classList.remove('d-none');
                }
                form.reset();
            } else if (errorEl) {
                errorEl.textContent = (data && data.message) || 'Please check your input fields.';
                errorEl.classList.remove('d-none');
            }
        } catch (err) {
            if (errorEl) {
                errorEl.textContent = 'Network error submitting your inquiry. Please try again.';
                errorEl.classList.remove('d-none');
            }
        } finally {
            if (submitBtn) {
                submitBtn.disabled = false;
            }
        }
    });
}
