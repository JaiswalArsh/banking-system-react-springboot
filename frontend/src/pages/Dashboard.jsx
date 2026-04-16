import React, { useState, useEffect, useCallback } from 'react';
import Navbar from '../components/Navbar';
import { accountAPI } from '../services/api';

const TABS = [
  { key: 'deposit',  label: 'Deposit',  icon: '💰' },
  { key: 'withdraw', label: 'Withdraw', icon: '💸' },
  { key: 'transfer', label: 'Transfer', icon: '🔄' },
];

const INR = (val) =>
  '₹' + parseFloat(val || 0).toLocaleString('en-IN', { minimumFractionDigits: 2 });

const txBadgeClass = (type) =>
  type === 'DEPOSIT' || type === 'TRANSFER_IN' ? 'badge-success' : 'badge-danger';

const EMPTY_FORM = { amount: '', description: '', toAccountNumber: '' };

function Dashboard({ user, setUser }) {
  const [account,      setAccount]      = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [activeTab,    setActiveTab]    = useState('deposit');
  const [form,         setForm]         = useState(EMPTY_FORM);
  const [message,      setMessage]      = useState({ text: '', type: '' });
  const [loading,      setLoading]      = useState(false);
  const [dataLoading,  setDataLoading]  = useState(true);

  const fetchData = useCallback(async () => {
    try {
      const [accRes, txRes] = await Promise.all([
        accountAPI.details(),
        accountAPI.transactions(),
      ]);
      setAccount(accRes.data);
      setTransactions(txRes.data.slice(0, 5));
    } catch (_) {}
  }, []);

  useEffect(() => {
    fetchData().finally(() => setDataLoading(false));
  }, [fetchData]);

  const handleChange = e =>
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));

  const handleTransaction = async () => {
    setMessage({ text: '', type: '' });
    const amt = parseFloat(form.amount);
    if (!form.amount || isNaN(amt) || amt <= 0) {
      setMessage({ text: 'Please enter a valid positive amount.', type: 'error' });
      return;
    }
    if (activeTab === 'transfer' && !form.toAccountNumber.trim()) {
      setMessage({ text: 'Recipient account number is required.', type: 'error' });
      return;
    }

    setLoading(true);
    try {
      const payload = { amount: amt, description: form.description.trim() || undefined };

      if (activeTab === 'deposit')   await accountAPI.deposit(payload);
      if (activeTab === 'withdraw')  await accountAPI.withdraw(payload);
      if (activeTab === 'transfer')  await accountAPI.transfer({
        ...payload,
        toAccountNumber: form.toAccountNumber.trim(),
      });

      await fetchData();
      setForm(EMPTY_FORM);
      setMessage({ text: 'Transaction completed successfully!', type: 'success' });
    } catch (err) {
      setMessage({ text: err.response?.data?.error || 'Transaction failed.', type: 'error' });
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <Navbar user={user} setUser={setUser} />
      <div className="page-layout">

        {/* ── Sidebar ── */}
        <aside className="sidebar">
          <div className="sidebar-section-label">Actions</div>
          {TABS.map(tab => (
            <button
              key={tab.key}
              className={`sidebar-link ${activeTab === tab.key ? 'active' : ''}`}
              onClick={() => { setActiveTab(tab.key); setMessage({ text: '', type: '' }); setForm(EMPTY_FORM); }}
            >
              <span className="icon">{tab.icon}</span>
              {tab.label}
            </button>
          ))}
        </aside>

        {/* ── Main ── */}
        <main className="main-content">

          {/* Stat row */}
          {dataLoading ? (
            <div className="empty-state">Loading account details…</div>
          ) : (
            <div className="stat-grid">
              <div className="stat-card">
                <span className="label">Account Number</span>
                <span className="value sm">{account?.accountNumber || '—'}</span>
              </div>
              <div className="stat-card">
                <span className="label">Account Type</span>
                <span className="value" style={{ fontSize: '1.1rem' }}>
                  {account?.accountType || '—'}
                </span>
              </div>
              <div className="stat-card">
                <span className="label">Available Balance</span>
                <span className="value accent">{INR(account?.balance)}</span>
              </div>
              <div className="stat-card">
                <span className="label">Account Holder</span>
                <span className="value" style={{ fontSize: '1rem' }}>{user?.fullName}</span>
              </div>
            </div>
          )}

          {/* Transaction form */}
          <div className="card">
            <h3>
              {TABS.find(t => t.key === activeTab)?.icon}{' '}
              {TABS.find(t => t.key === activeTab)?.label} Funds
            </h3>

            {message.text && (
              <div className={`alert alert-${message.type === 'success' ? 'success' : 'error'}`}>
                {message.text}
              </div>
            )}

            <div className="form-group">
              <label>Amount (₹)</label>
              <input
                name="amount"
                type="number"
                min="1"
                step="0.01"
                placeholder="Enter amount"
                value={form.amount}
                onChange={handleChange}
              />
            </div>

            {activeTab === 'transfer' && (
              <div className="form-group">
                <label>Recipient Account Number</label>
                <input
                  name="toAccountNumber"
                  type="text"
                  placeholder="e.g. ACC0001000002"
                  value={form.toAccountNumber}
                  onChange={handleChange}
                />
              </div>
            )}

            <div className="form-group">
              <label>Description (optional)</label>
              <input
                name="description"
                type="text"
                placeholder="Reason / note"
                value={form.description}
                onChange={handleChange}
              />
            </div>

            <button
              className="btn btn-primary"
              onClick={handleTransaction}
              disabled={loading}
            >
              {loading
                ? 'Processing…'
                : `Confirm ${TABS.find(t => t.key === activeTab)?.label}`}
            </button>
          </div>

          {/* Recent transactions */}
          <div className="card">
            <h3>📋 Recent Transactions</h3>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Type</th>
                    <th>Amount (₹)</th>
                    <th>Balance After (₹)</th>
                    <th>Description</th>
                  </tr>
                </thead>
                <tbody>
                  {transactions.length === 0 ? (
                    <tr>
                      <td colSpan="5" className="empty-state">No transactions yet.</td>
                    </tr>
                  ) : (
                    transactions.map(tx => (
                      <tr key={tx.transactionId}>
                        <td>{new Date(tx.createdAt).toLocaleDateString('en-IN')}</td>
                        <td>
                          <span className={`badge ${txBadgeClass(tx.transactionType)}`}>
                            {tx.transactionType.replace('_', ' ')}
                          </span>
                        </td>
                        <td style={{ fontWeight: 600 }}>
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
          </div>

        </main>
      </div>
    </>
  );
}

export default Dashboard;
