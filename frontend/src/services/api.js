import axios from 'axios';

const API = axios.create({
  baseURL: 'http://localhost:8080/api',
  withCredentials: true,         // sends session cookie
  headers: { 'Content-Type': 'application/json' }
});

// ── Auth ──────────────────────────────────────────────────────
export const authAPI = {
  register: (data)    => API.post('/auth/register', data),
  login:    (data)    => API.post('/auth/login', data),
  logout:   ()        => API.post('/auth/logout'),
  me:       ()        => API.get('/auth/me'),
};

// ── Account (User) ─────────────────────────────────────────────
export const accountAPI = {
  details:      ()      => API.get('/account/details'),
  deposit:      (data)  => API.post('/account/deposit', data),
  withdraw:     (data)  => API.post('/account/withdraw', data),
  transfer:     (data)  => API.post('/account/transfer', data),
  transactions: ()      => API.get('/account/transactions'),
};

// ── Admin ──────────────────────────────────────────────────────
export const adminAPI = {
  users:          ()   => API.get('/admin/users'),
  accounts:       ()   => API.get('/admin/accounts'),
  transactions:   ()   => API.get('/admin/transactions'),
  toggleUser: (id)     => API.put(`/admin/users/${id}/toggle`),
};

export default API;
