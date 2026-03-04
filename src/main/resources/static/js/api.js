/**
 * JuiceBiz - Frontend API helpers
 * All calls use credentials: 'include' so the session cookie is sent and the server knows who is logged in.
 */
const API_BASE = '';

/** Generic request: GET/POST/PUT/DELETE. Throws if response is not ok (e.g. 401, 400). */
async function api(path, options = {}) {
    const res = await fetch(API_BASE + path, {
        ...options,
        credentials: 'include',  // send session cookie
        headers: { 'Content-Type': 'application/json', ...options.headers }
    });
    const text = await res.text();
    const data = text ? JSON.parse(text) : null;
    if (!res.ok) throw { status: res.status, ...data };
    return data;
}

function get(path) { return api(path, { method: 'GET' }); }
function post(path, body) { return api(path, { method: 'POST', body: JSON.stringify(body) }); }
function put(path, body) { return api(path, { method: 'PUT', body: JSON.stringify(body) }); }
function del(path) { return api(path, { method: 'DELETE' }); }

function redirectToLogin() {
    window.location.href = '/login.html';
}

/** Call this on pages that require login. If not logged in, redirects to login. Returns current user. */
async function ensureAuth() {
    try {
        const user = await get('/api/auth/profile');
        return user;
    } catch (e) {
        if (e.status === 401) redirectToLogin();
        throw e;
    }
}

/** Call this on admin pages. If not admin, redirects to customer dashboard. Returns current user or null. */
async function ensureAdmin() {
    const user = await ensureAuth();
    if (user.role !== 'ADMIN') {
        window.location.href = '/customer/dashboard.html';
        return null;
    }
    return user;
}
