/* ============================================================
   api.js - shared helpers used by every page
   - api.get/post/put/delete : call the Spring Boot REST API
   - showToast              : small success / error popup
   - escapeHtml             : prevents HTML injection when showing user data
   ============================================================ */

const API_BASE = '/api';

/**
 * Error thrown when the server returns a non-2xx status.
 * It keeps the JSON body (message + validationErrors) from GlobalExceptionHandler.
 */
class ApiError extends Error {
    constructor(status, body) {
        super(body && body.message ? body.message : `Request failed with status ${status}`);
        this.status = status;
        this.validationErrors = body && body.validationErrors ? body.validationErrors : null;
    }
}

/**
 * Spring Security needs a CSRF token on every POST / PUT / DELETE.
 * We ask the server for the current token right before sending the request.
 */
async function getCsrfToken() {
    const response = await fetch('/api/auth/csrf');
    return response.json(); // { headerName, parameterName, token }
}

async function request(method, path, body) {
    const options = {
        method,
        headers: { 'Accept': 'application/json' }
    };
    if (method !== 'GET') {
        const csrf = await getCsrfToken();
        options.headers[csrf.headerName] = csrf.token;
    }
    if (body !== undefined) {
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(API_BASE + path, options);
    } catch (networkError) {
        throw new ApiError(0, { message: 'Cannot reach the server. Is the application running?' });
    }

    if (response.status === 401) {
        // Not logged in (or the session expired): go to the login page
        window.location.href = '/login.html?expired';
        throw new ApiError(401, { message: 'Please log in to continue.' });
    }

    if (response.status === 204) {
        return null; // No Content (e.g. after DELETE)
    }

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        throw new ApiError(response.status, data);
    }
    return data;
}

const api = {
    get: (path) => request('GET', path),
    post: (path, body) => request('POST', path, body),
    put: (path, body) => request('PUT', path, body),
    delete: (path) => request('DELETE', path)
};

/* ---------- UI helpers ---------- */

function escapeHtml(value) {
    if (value === null || value === undefined) {
        return '';
    }
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

const currencyFormatter = new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2
});

function formatCurrency(amount) {
    return currencyFormatter.format(Number(amount));
}

function formatDate(isoDate) {
    if (!isoDate) {
        return '';
    }
    const [year, month, day] = isoDate.split('-').map(Number);
    return new Date(year, month - 1, day).toLocaleDateString('en-IN', {
        day: '2-digit', month: 'short', year: 'numeric'
    });
}

function initials(firstName, lastName) {
    return ((firstName || '').charAt(0) + (lastName || '').charAt(0)).toUpperCase();
}

function statusBadge(status) {
    const isActive = status === 'ACTIVE';
    return `<span class="badge rounded-pill ${isActive ? 'text-bg-success' : 'text-bg-secondary'}">
                ${isActive ? 'Active' : 'Inactive'}
            </span>`;
}

/**
 * Shows a Bootstrap toast in the top-right corner.
 * type: 'success' | 'danger' | 'warning'
 */
function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'toast-container position-fixed top-0 end-0 p-3';
        document.body.appendChild(container);
    }

    const icon = type === 'success' ? 'bi-check-circle-fill' : 'bi-exclamation-triangle-fill';
    const toastElement = document.createElement('div');
    toastElement.className = `toast align-items-center text-bg-${type} border-0`;
    toastElement.setAttribute('role', 'alert');
    toastElement.innerHTML = `
        <div class="d-flex">
            <div class="toast-body"><i class="bi ${icon} me-2"></i>${escapeHtml(message)}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>`;
    container.appendChild(toastElement);

    const toast = new bootstrap.Toast(toastElement, { delay: 3500 });
    toastElement.addEventListener('hidden.bs.toast', () => toastElement.remove());
    toast.show();
}

/**
 * Marks form fields as invalid using the validationErrors map returned by the API.
 * Each input must have name="fieldName" and a sibling <div class="invalid-feedback">.
 */
function showFieldErrors(form, validationErrors) {
    clearFieldErrors(form);
    if (!validationErrors) {
        return;
    }
    Object.entries(validationErrors).forEach(([field, message]) => {
        const input = form.querySelector(`[name="${field}"]`);
        if (input) {
            input.classList.add('is-invalid');
            const feedback = input.parentElement.querySelector('.invalid-feedback');
            if (feedback) {
                feedback.textContent = message;
            }
        }
    });
}

function clearFieldErrors(form) {
    form.querySelectorAll('.is-invalid').forEach((input) => input.classList.remove('is-invalid'));
}

/** Delays a function call until the user stops typing (used for the search box). */
function debounce(fn, delayMs) {
    let timer;
    return (...args) => {
        clearTimeout(timer);
        timer = setTimeout(() => fn(...args), delayMs);
    };
}

/* ---------- Logged-in user ---------- */

let currentUser = null;

function isAdmin() {
    return currentUser !== null && currentUser.roles.includes('ADMIN');
}

/**
 * Loads the logged-in user (GET /api/auth/me), shows the name + logout button in the navbar
 * and hides every element with class "admin-only" for the read-only demo user.
 * Every page calls this first.
 */
async function initAuth() {
    currentUser = await api.get('/auth/me');

    document.querySelectorAll('.admin-only').forEach((element) => {
        element.classList.toggle('d-none', !isAdmin());
    });

    const userArea = document.getElementById('userArea');
    if (userArea) {
        const roleBadge = isAdmin()
            ? '<span class="badge text-bg-light">Admin</span>'
            : '<span class="badge text-bg-warning">Read-only</span>';
        userArea.innerHTML = `
            <span class="text-white small"><i class="bi bi-person-circle me-1"></i>${escapeHtml(currentUser.username)}</span>
            ${roleBadge}
            <button class="btn btn-sm btn-outline-light" id="logoutBtn"><i class="bi bi-box-arrow-right me-1"></i>Logout</button>`;
        document.getElementById('logoutBtn').addEventListener('click', logout);
    }
}

async function logout() {
    const csrf = await getCsrfToken();
    await fetch('/logout', { method: 'POST', headers: { [csrf.headerName]: csrf.token } });
    window.location.href = '/login.html?logout';
}
