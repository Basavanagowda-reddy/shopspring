/* ============================================================
   utils.js — Shared UI helpers used across all pages
   ============================================================ */

/* ── Toast notification ─────────────────────────────────── */
function showToast(message, type = 'success') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast-msg toast-${type}`;
  toast.innerHTML = `
    <i class="bi bi-${type === 'success' ? 'check-circle' :
                      type === 'error' ? 'exclamation-triangle' :
                      'info-circle'} me-2"></i>${message}`;
  container.appendChild(toast);

  // Auto-remove after 3 seconds
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transition = 'opacity 0.3s';
    setTimeout(() => toast.remove(), 300);
  }, 3000);
}

/* ── Spinner ─────────────────────────────────────────────── */
function showSpinner(containerId) {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = `
    <div class="spinner-overlay">
      <div class="spinner-border text-warning" role="status"></div>
      <p class="mt-2">Loading...</p>
    </div>`;
}

/* ── Format currency ────────────────────────────────────── */
function formatPrice(price) {
  return '$' + parseFloat(price).toFixed(2);
}

/* ── Truncate text ──────────────────────────────────────── */
function truncate(text, maxLen = 60) {
  if (!text) return '';
  return text.length > maxLen ? text.substring(0, maxLen) + '...' : text;
}

/* ── Render shared Navbar HTML ──────────────────────────── */
function renderNavbar() {
  const user  = getCurrentUserLocal ? getCurrentUserLocal() : null;
  const count = getCartCount ? getCartCount() : 0;

  const authLinks = isLoggedIn()
    ? `<span class="text-white-50 small me-2">
         <i class="bi bi-person-circle me-1"></i>${user?.firstName || 'User'}
       </span>
       <button onclick="logout()" class="btn btn-outline-light btn-sm">Logout</button>`
    : `<a href="login.html"    class="btn btn-outline-light btn-sm me-1">Login</a>
       <a href="register.html" class="btn btn-warning btn-sm">Register</a>`;

  const adminLink = isAdmin()
    ? `<li class="nav-item">
         <a class="nav-link text-warning" href="admin.html">
           <i class="bi bi-gear-fill me-1"></i>Admin
         </a>
       </li>`
    : '';

  const ordersLink = isLoggedIn()
    ? `<li class="nav-item">
         <a class="nav-link" href="orders.html">My Orders</a>
       </li>`
    : '';

  document.getElementById('navbar-placeholder').innerHTML = `
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top shadow">
      <div class="container">
        <a class="navbar-brand fw-bold" href="index.html">
          <i class="bi bi-bag-heart-fill text-warning me-1"></i>ShopSpring
        </a>
        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse" data-bs-target="#navMenu">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navMenu">
          <ul class="navbar-nav me-auto">
            <li class="nav-item"><a class="nav-link" href="index.html">Home</a></li>
            <li class="nav-item"><a class="nav-link" href="products.html">Products</a></li>
            ${ordersLink}
            ${adminLink}
          </ul>
          <div class="d-flex align-items-center gap-2">
            <a href="cart.html" class="btn btn-outline-warning btn-sm position-relative">
              <i class="bi bi-cart3 me-1"></i>Cart
              <span id="cart-count" class="cart-count"
                    style="display:${count > 0 ? 'flex' : 'none'}">
                ${count}
              </span>
            </a>
            ${authLinks}
          </div>
        </div>
      </div>
    </nav>`;
}

/* ── Render shared Footer HTML ──────────────────────────── */
function renderFooter() {
  const el = document.getElementById('footer-placeholder');
  if (el) el.innerHTML = `
    <footer class="bg-dark text-white text-center py-4 mt-5">
      <p class="mb-1 fw-bold">
        <i class="bi bi-bag-heart-fill text-warning me-1"></i>ShopSpring
      </p>
      <p class="text-white-50 small mb-0">Built with Spring Boot + HTML/CSS/JS</p>
    </footer>`;
}

/* ── Build product card HTML ─────────────────────────────── */
function productCardHTML(product) {
  const img   = product.imageUrl || 'https://via.placeholder.com/300x200?text=No+Image';
  const price = formatPrice(product.price);
  const cat   = product.categoryName || '';
  const stock = product.stockQuantity > 0;

  return `
    <div class="col">
      <div class="card h-100 shadow-sm product-card">
        <img src="${img}" alt="${product.name}"
             class="card-img-top product-img"/>
        <div class="card-body d-flex flex-column">
          ${cat ? `<span class="badge bg-secondary mb-2 align-self-start">${cat}</span>` : ''}
          <h5 class="card-title fw-bold">${product.name}</h5>
          <p class="text-muted small">${truncate(product.description)}</p>
          <p class="text-success fw-bold fs-5 mt-auto mb-2">${price}</p>
          <div class="d-flex gap-2">
            <a href="product.html?id=${product.id}"
               class="btn btn-outline-dark btn-sm flex-grow-1">
              <i class="bi bi-eye me-1"></i>View
            </a>
            <button class="btn btn-warning btn-sm"
                    onclick="addToCart(${JSON.stringify(product).replace(/"/g,'&quot;')}, 1)"
                    ${stock ? '' : 'disabled'}>
              <i class="bi bi-cart-plus"></i>
            </button>
          </div>
        </div>
      </div>
    </div>`;
}