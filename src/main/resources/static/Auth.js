/* ============================================================
   auth.js — Authentication helpers
   Token stored in localStorage
   ============================================================ */

/* ── Check if user is logged in ─────────────────────────── */
function isLoggedIn() {
  return !!localStorage.getItem('token');
}

/* ── Get logged-in user object ──────────────────────────── */
function getCurrentUserLocal() {
  const data = localStorage.getItem('user');
  return data ? JSON.parse(data) : null;
}

/* ── Check if user is admin ─────────────────────────────── */
function isAdmin() {
  const user = getCurrentUserLocal();
  return user && user.role === 'ADMIN';
}

/* ── Save login data ────────────────────────────────────── */
function saveLoginData(token, user) {
  localStorage.setItem('token', token);
  localStorage.setItem('user', JSON.stringify(user));
}

/* ── Logout ─────────────────────────────────────────────── */
function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  window.location.href = 'login.html';
}

/* ── Redirect if not logged in ──────────────────────────── */
function requireLogin() {
  if (!isLoggedIn()) {
    window.location.href = 'login.html';
  }
}

/* ── Redirect if not admin ──────────────────────────────── */
function requireAdmin() {
  if (!isAdmin()) {
    window.location.href = 'index.html';
  }
}