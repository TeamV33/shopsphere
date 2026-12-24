let cachedCsrfToken: string | null = null;

export async function fetchCsrfToken(): Promise<string> {
    if (cachedCsrfToken !== null) {
        return cachedCsrfToken;
    }
    try {
        const res = await fetch('/libs/granite/csrf/token.json', {
            credentials: 'same-origin'
        });
        if (res.ok) {
            const data = await res.json();
            if (data && typeof data.token === 'string') {
                cachedCsrfToken = data.token;
                return cachedCsrfToken;
            }
        }
    } catch (e) {
        // Ignore on anonymous publish if CSRF endpoint is restricted
    }
    cachedCsrfToken = '';
    return '';
}

export async function apiGet<T>(url: string): Promise<T> {
    const res = await fetch(url, {
        method: 'GET',
        credentials: 'same-origin',
        headers: {
            Accept: 'application/json'
        }
    });
    if (!res.ok) {
        throw new Error(`Request failed (${res.status})`);
    }
    return res.json() as Promise<T>;
}

export async function apiPost<T>(url: string, body: unknown): Promise<{ status: number; data: T }> {
    const token = await fetchCsrfToken();
    const headers: Record<string, string> = {
        'Content-Type': 'application/json',
        Accept: 'application/json'
    };
    if (token) {
        headers['CSRF-Token'] = token;
    }
    const res = await fetch(url, {
        method: 'POST',
        credentials: 'same-origin',
        headers,
        body: JSON.stringify(body)
    });
    const data = await res.json() as T;
    return { status: res.status, data };
}

export function escapeHtml(raw: string | undefined | null): string {
    const str = String(raw || '');
    return str
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
