/* ============================================================
   cart.js — Shopping Cart (stored in localStorage)
   Cart = array of { product, quantity } objects
   ============================================================ */

/* ── Read cart from localStorage ───────────────────────── */
function getCart() {
  const data = localStorage.getItem('cart');
  return data ? JSON.parse(data) : [];
}

/* ── Save cart to localStorage ─────────────────────────── */
function saveCart(cart) {
  localStorage.setItem('cart', JSON.stringify(cart));
  updateCartBadge();
}

/* ── Add item to cart ───────────────────────────────────── */
function addToCart(product, quantity = 1) {
  const cart = getCart();
  const existing = cart.find(i => i.product.id === product.id);

  if (existing) {
    existing.quantity += quantity;
  } else {
    cart.push({ product, quantity });
  }

  saveCart(cart);
  showToast(`${product.name} added to cart!`, 'success');
}

/* ── Remove item from cart ──────────────────────────────── */
function removeFromCart(productId) {
  const cart = getCart().filter(i => i.product.id !== productId);
  saveCart(cart);
}

/* ── Update quantity ────────────────────────────────────── */
function updateCartQty(productId, quantity) {
  const cart = getCart();
  const item = cart.find(i => i.product.id === productId);
  if (item) {
    if (quantity <= 0) {
      removeFromCart(productId);
      return;
    }
    item.quantity = quantity;
    saveCart(cart);
  }
}

/* ── Clear entire cart ──────────────────────────────────── */
function clearCart() {
  localStorage.removeItem('cart');
  updateCartBadge();
}

/* ── Cart totals ────────────────────────────────────────── */
function getCartTotal() {
  return getCart().reduce((sum, i) => sum + i.product.price * i.quantity, 0);
}

function getCartCount() {
  return getCart().reduce((sum, i) => sum + i.quantity, 0);
}

/* ── Update navbar badge ────────────────────────────────── */
function updateCartBadge() {
  const badge = document.getElementById('cart-count');
  if (badge) {
    const count = getCartCount();
    badge.textContent = count;
    badge.style.display = count > 0 ? 'flex' : 'none';
  }
}