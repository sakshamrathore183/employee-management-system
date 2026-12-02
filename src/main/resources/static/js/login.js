/* ============================================================
   login.js - prepares the login form
   1. Gets a CSRF token (Spring Security rejects POST /login without it)
   2. Shows error / logout / session-expired messages from the URL
   3. Shows the read-only demo account
   ============================================================ */

document.addEventListener('DOMContentLoaded', async () => {
    const params = new URLSearchParams(window.location.search);
    if (params.has('error')) document.getElementById('errorAlert').classList.remove('d-none');
    if (params.has('logout')) document.getElementById('logoutAlert').classList.remove('d-none');
    if (params.has('expired')) document.getElementById('expiredAlert').classList.remove('d-none');

    document.getElementById('togglePassword').addEventListener('click', togglePassword);
    document.getElementById('useDemoBtn').addEventListener('click', fillDemoAccount);

    await loadCsrfToken();
    await loadDemoAccount();
});

async function loadCsrfToken() {
    try {
        const response = await fetch('/api/auth/csrf');
        const csrf = await response.json();
        const input = document.getElementById('csrfInput');
        input.name = csrf.parameterName;
        input.value = csrf.token;
        document.getElementById('signInBtn').disabled = false;
    } catch (error) {
        const alert = document.getElementById('errorAlert');
        alert.textContent = 'Cannot reach the server. Please try again in a moment.';
        alert.classList.remove('d-none');
    }
}

async function loadDemoAccount() {
    try {
        const response = await fetch('/api/auth/demo-account');
        const demo = await response.json();
        if (demo.enabled) {
            document.getElementById('demoUsername').textContent = demo.username;
            document.getElementById('demoPassword').textContent = demo.password;
            document.getElementById('demoCard').classList.remove('d-none');
        }
    } catch (error) {
        // demo account box simply stays hidden
    }
}

function fillDemoAccount() {
    document.getElementById('username').value = document.getElementById('demoUsername').textContent;
    document.getElementById('password').value = document.getElementById('demoPassword').textContent;
    document.getElementById('signInBtn').focus();
}

function togglePassword() {
    const input = document.getElementById('password');
    const icon = document.querySelector('#togglePassword i');
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    icon.className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
}
