// ─── Hiển thị thông báo ───────────────────────────────────

function showError(message) {
    const el = document.getElementById('errorAlert');
    const success = document.getElementById('successAlert');
    if (success) success.style.display = 'none';
    if (el) {
        el.textContent = message;
        el.style.display = 'block';
    }
}

function showSuccess(message) {
    const el = document.getElementById('successAlert');
    const error = document.getElementById('errorAlert');
    if (error) error.style.display = 'none';
    if (el) {
        el.textContent = message;
        el.style.display = 'block';
    }
}

// ─── Fetch có kèm JWT + auto refresh token ────────────────

async function authFetch(url, options = {}) {
    const token = localStorage.getItem('access_token');

    const response = await fetch(url, {
        ...options,
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`,
            ...options.headers
        }
    });

    // Token hết hạn → thử refresh
    if (response.status === 401) {
        const refreshed = await tryRefreshToken();
        if (refreshed) {
            // Retry request với token mới
            const newToken = localStorage.getItem('access_token');
            const retryResponse = await fetch(url, {
                ...options,
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${newToken}`,
                    ...options.headers
                }
            });
            if (retryResponse.ok) return retryResponse.json();
        }
        // Refresh thất bại → về login
        localStorage.removeItem('access_token');
        localStorage.removeItem('refresh_token');
        location.href = '/login.html';
        return null;
    }

    if (!response.ok) return null;
    return response.json();
}

// ─── Tự động refresh access token ────────────────────────

async function tryRefreshToken() {
    const refreshToken = localStorage.getItem('refresh_token');
    if (!refreshToken) return false;

    try {
        const response = await fetch('/api/auth/refresh', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refresh_token: refreshToken })
        });

        if (!response.ok) return false;

        const data = await response.json();
        localStorage.setItem('access_token', data.access_token);
        return true;
    } catch {
        return false;
    }
}