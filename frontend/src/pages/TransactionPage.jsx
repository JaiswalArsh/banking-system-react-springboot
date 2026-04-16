import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { accountAPI } from '../services/api';

const FILTERS = ['ALL', 'DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT'];

const badgeClass = (type) =>
  type === 'DEPOSIT' || type === 'TRANSFER_IN' ? 'badge-success' : 'badge-danger';

function TransactionPage({ user, setUser }) {
  const [transactions, setTransactions] = useState([]);
  const [filter,       setFilter]       = useState('ALL');
  const [loading,      setLoading]      = useState(true);

  useEffect(() => {
    accountAPI.transactions()
      .then(r => setTransactions(r.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const filtered = filter === 'ALL'
    ? transactions
    : transactions.filter(t => t.transactionType === filter);

  const totalCredit = transactions
    .filter(t => t.transactionType === 'DEPOSIT' || t.transactionType === 'TRANSFER_IN')
    .reduce((s, t) => s + parseFloat(t.amount), 0);

  const totalDebit = transactions
    .filter(t => t.transactionType === 'WITHDRAWAL' || t.transactionType === 'TRANSFER_OUT')
    .reduce((s, t) => s + parseFloat(t.amount), 0);

  return (
    <>
      <Navbar user={user} setUser={setUser} />

      <div className="main-content" style={{ maxWidth: '1200px', margin: '0 auto' }}>
        <h2 className="page-title">📋 Transaction History</h2>

        {/* Summary stats */}
        <div className="stat-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))' }}>
          <div className="stat-card">
            <span className="label">Total Transactions</span>
            <span className="value">{transactions.length}</span>
          </div>
          <div className="stat-card">
            <span className="label">Total Credits</span>
            <span className="value accent">
              ₹{totalCredit.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
            </span>
          </div>
          <div className="stat-card">
            <span className="label">Total Debits</span>
            <span className="value" style={{ color: 'var(--danger)' }}>
              ₹{totalDebit.toLocaleString('en-IN', { minimumFractionDigits: 2 })}
            </span>
          </div>
        </div>

        {/* Filter tabs */}
        <div className="tab-bar">
          {FILTERS.map(f => (
            <button
              key={f}
              className={`tab-btn ${filter === f ? 'active' : ''}`}
              onClick={() => setFilter(f)}
            >
              {f.replace('_', ' ')}
            </button>
          ))}
        </div>

        {/* Table */}
        <div className="card">
          {loading ? (
            <div className="empty-state">Loading transactions…</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Date &amp; Time</th>
                    <th>Type</th>
                    <th>Amount (₹)</th>
                    <th>Balance After (₹)</th>
                    <th>Description</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.length === 0 ? (
                    <tr>
                      <td colSpan="6" className="empty-state">
                        No records found for this filter.
                      </td>
                    </tr>
                  ) : (
                    filtered.map((tx, i) => (
                      <tr key={tx.transactionId}>
                        <td style={{ color: 'var(--text-muted)' }}>{i + 1}</td>
                        <td>{new Date(tx.createdAt).toLocaleString('en-IN')}</td>
                        <td>
                          <span className={`badge ${badgeClass(tx.transactionType)}`}>
                            {tx.transactionType.replace('_', ' ')}
                          </span>
                        </td>
                        <td style={{ fontWeight: 700 }}>
                          {parseFloat(tx.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td>
                          {parseFloat(tx.balanceAfter).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                        <td className="wrap">{tx.description}</td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </>
  );
}

export default TransactionPage;
