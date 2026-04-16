import React, { useState, useEffect, useCallback } from 'react';
import Navbar from '../components/Navbar';
import { adminAPI } from '../services/api';

const VIEWS = [
  { key: 'users',        label: '👥 Users' },
  { key: 'accounts',     label: '🏦 Accounts' },
  { key: 'transactions', label: '📋 Transactions' },
];

const txBadgeClass = (type) =>
  type === 'DEPOSIT' || type === 'TRANSFER_IN' ? 'badge-success' : 'badge-danger';

function AdminDashboard({ user, setUser }) {
  const [view,         setView]         = useState('users');
  const [users,        setUsers]        = useState([]);
  const [accounts,     setAccounts]     = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [loading,      setLoading]      = useState(true);

  const fetchAll = useCallback(async () => {
    try {
      const [u, a, t] = await Promise.all([
        adminAPI.users(),
        adminAPI.accounts(),
        adminAPI.transactions(),
      ]);
      setUsers(u.data);
      setAccounts(a.data);
      setTransactions(t.data);
    } catch (_) {}
  }, []);

  useEffect(() => {
    fetchAll().finally(() => setLoading(false));
  }, [fetchAll]);

  const handleToggle = async (userId) => {
    try {
      await adminAPI.toggleUser(userId);
      await fetchAll();
    } catch (err) {
      alert(err.response?.data?.error || 'Failed to toggle user status.');
    }
  };

  const totalDeposits = transactions
    .filter(t => t.transactionType === 'DEPOSIT')
    .reduce((s, t) => s + parseFloat(t.amount), 0);

  return (
    <>
      <Navbar user={user} setUser={setUser} />
      <div className="page-layout">

        {/* ── Sidebar ── */}
        <aside className="sidebar">
          <div className="sidebar-section-label">Admin</div>
          {VIEWS.map(v => (
            <button
              key={v.key}
              className={`sidebar-link ${view === v.key ? 'active' : ''}`}
              onClick={() => setView(v.key)}
            >
              {v.label}
            </button>
          ))}
        </aside>

        {/* ── Main ── */}
        <main className="main-content">
          <h2 className="page-title">🛡️ Admin Dashboard</h2>

          {/* Summary stats */}
          <div className="stat-grid">
            <div className="stat-card">
              <span className="label">Total Users</span>
              <span className="value">{users.length}</span>
            </div>
            <div className="stat-card">
              <span className="label">Active Users</span>
              <span className="value accent">{users.filter(u => u.active).length}</span>
            </div>
            <div className="stat-card">
              <span className="label">Total Accounts</span>
              <span className="value">{accounts.length}</span>
            </div>
            <div className="stat-card">
              <span className="label">Total Transactions</span>
              <span className="value">{transactions.length}</span>
            </div>
            <div className="stat-card">
              <span className="label">Total Deposits (₹)</span>
              <span className="value accent">
                {totalDeposits.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
              </span>
            </div>
          </div>

          {loading && <div className="empty-state">Loading data…</div>}

          {/* ── Users View ── */}
          {!loading && view === 'users' && (
            <div className="card">
              <h3>👥 All Registered Users</h3>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Full Name</th>
                      <th>Username</th>
                      <th>Email</th>
                      <th>Phone</th>
                      <th>Role</th>
                      <th>Status</th>
                      <th>Registered</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {users.map((u, i) => (
                      <tr key={u.userId}>
                        <td style={{ color: 'var(--text-muted)' }}>{i + 1}</td>
                        <td>{u.fullName}</td>
                        <td><code>{u.username}</code></td>
                        <td>{u.email}</td>
                        <td>{u.phone || '—'}</td>
                        <td>
                          <span className={`badge ${u.role === 'ADMIN' ? 'badge-warning' : 'badge-info'}`}>
                            {u.role}
                          </span>
                        </td>
                        <td>
                          <span className={`badge ${u.active ? 'badge-success' : 'badge-danger'}`}>
                            {u.active ? 'Active' : 'Disabled'}
                          </span>
                        </td>
                        <td>{new Date(u.createdAt).toLocaleDateString('en-IN')}</td>
                        <td>
                          {u.role !== 'ADMIN' && (
                            <button
                              className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-success'}`}
                              onClick={() => handleToggle(u.userId)}
                            >
                              {u.active ? 'Disable' : 'Enable'}
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* ── Accounts View ── */}
          {!loading && view === 'accounts' && (
            <div className="card">
              <h3>🏦 All Bank Accounts</h3>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Account Number</th>
                      <th>Owner</th>
                      <th>Type</th>
                      <th>Balance (₹)</th>
                      <th>Created</th>
                    </tr>
                  </thead>
                  <tbody>
                    {accounts.map((a, i) => (
                      <tr key={a.accountId}>
                        <td style={{ color: 'var(--text-muted)' }}>{i + 1}</td>
                        <td><code>{a.accountNumber}</code></td>
                        <td>{a.ownerName}</td>
                        <td>
                          <span className="badge badge-info">{a.accountType}</span>
                        </td>
                        <td style={{ fontWeight: 700 }}>
                          {parseFloat(a.balance).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td>{new Date(a.createdAt).toLocaleDateString('en-IN')}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* ── Transactions View ── */}
          {!loading && view === 'transactions' && (
            <div className="card">
              <h3>📋 All System Transactions</h3>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>#</th>
                      <th>Account No.</th>
                      <th>Type</th>
                      <th>Amount (₹)</th>
                      <th>Balance After (₹)</th>
                      <th>Description</th>
                      <th>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {transactions.map((t, i) => (
                      <tr key={t.transactionId}>
                        <td style={{ color: 'var(--text-muted)' }}>{i + 1}</td>
                        <td><code>{t.accountNumber}</code></td>
                        <td>
                          <span className={`badge ${txBadgeClass(t.transactionType)}`}>
                            {t.transactionType.replace('_', ' ')}
                          </span>
                        </td>
                        <td style={{ fontWeight: 700 }}>
                          {parseFloat(t.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td>
                          {parseFloat(t.balanceAfter).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td className="wrap">{t.description}</td>
                        <td>{new Date(t.createdAt).toLocaleDateString('en-IN')}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

        </main>
      </div>
    </>
  );
}

export default AdminDashboard;
