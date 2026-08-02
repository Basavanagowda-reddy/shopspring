/* api.js — All HTTP calls to Spring Boot REST API
   FIXED: BASE_URL port 8080 matches server.port in application.properties */

const BASE_URL = 'http://localhost:8080/api';

function getHeaders(includeAuth = true) {
  const headers = { 'Content-Type': 'application/json' };
  if (includeAuth) {
    const token = localStorage.getItem('token');
    if (token) headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

async function handleResponse(res) {
  if (res.status === 401) {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = 'login.html';
    return;
  }
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(err.message || `HTTP ${res.status}`);
  }
  if (res.status === 204) return null;
  return res.json();
}

async function getAllProducts(page=0,size=8,sort='name') {
  return handleResponse(await fetch(`${BASE_URL}/products?page=${page}&size=${size}&sort=${sort}`,{headers:getHeaders(false)}));
}
async function getProductById(id) {
  return handleResponse(await fetch(`${BASE_URL}/products/${id}`,{headers:getHeaders(false)}));
}
async function searchProducts(keyword) {
  return handleResponse(await fetch(`${BASE_URL}/products/search?keyword=${encodeURIComponent(keyword)}`,{headers:getHeaders(false)}));
}
async function createProduct(data) {
  return handleResponse(await fetch(`${BASE_URL}/products`,{method:'POST',headers:getHeaders(),body:JSON.stringify(data)}));
}
async function updateProduct(id,data) {
  return handleResponse(await fetch(`${BASE_URL}/products/${id}`,{method:'PUT',headers:getHeaders(),body:JSON.stringify(data)}));
}
async function deleteProduct(id) {
  return handleResponse(await fetch(`${BASE_URL}/products/${id}`,{method:'DELETE',headers:getHeaders()}));
}
async function getAllCategories() {
  return handleResponse(await fetch(`${BASE_URL}/categories`,{headers:getHeaders(false)}));
}
async function registerUser(data) {
  return handleResponse(await fetch(`${BASE_URL}/auth/register`,{method:'POST',headers:getHeaders(false),body:JSON.stringify(data)}));
}
async function loginUser(email,password) {
  return handleResponse(await fetch(`${BASE_URL}/auth/login`,{method:'POST',headers:getHeaders(false),body:JSON.stringify({email,password})}));
}
async function getCurrentUser() {
  return handleResponse(await fetch(`${BASE_URL}/auth/me`,{headers:getHeaders()}));
}
async function getMyOrders() {
  return handleResponse(await fetch(`${BASE_URL}/orders/my`,{headers:getHeaders()}));
}
async function placeOrder(data) {
  return handleResponse(await fetch(`${BASE_URL}/orders`,{method:'POST',headers:getHeaders(),body:JSON.stringify(data)}));
}