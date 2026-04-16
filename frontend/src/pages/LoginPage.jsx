import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authAPI } from '../services/api';

function LoginPage({ setUser }) {
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleChange = e =>
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));

  const handleSubmit = async e => {
    e.preventDefault();
    if (!form.username.trim() || !form.password.trim()) {
      setError('Username and password are required.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      await authAPI.login(form);
      const meRes = await authAPI.me();
      setUser(meRes.data);
      navigate(meRes.data.role === 'ADMIN' ? '/admin' : '/dashboard');
    } catch (err) {
      setError(err.response?.data?.error || 'Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="logo">🏦 SecureBank</div>
        <h2>Welcome Back</h2>
        <p className="subtitle">Sign in to manage your account</p>

        {error && <div className="alert alert-error">{error}</div>}

        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
              id="username"
              name="username"
              type="text"
              placeholder="Enter your username"
              value={form.username}
              onChange={handleChange}
              autoComplete="username"
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              name="password"
              type="password"
              placeholder="Enter your password"
              value={form.password}
              onChange={handleChange}
              autoComplete="current-password"
            />
          </div>

          <button
            className="btn btn-primary btn-full"
            type="submit"
            disabled={loading}
            style={{ marginTop: '0.5rem' }}
          >
            {loading ? 'Signing in…' : 'Sign In'}
          </button>
        </form>

        <p style={{ marginTop: '1.2rem', textAlign: 'center', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
          Don't have an account?{' '}
          <Link className="link-text" to="/signup">Create one</Link>
        </p>

        {/* Demo credentials hint */}
        <div style={{
          marginTop: '1.5rem',
          padding: '0.75rem',
          background: '#f0f4ff',
          borderRadius: '8px',
          fontSize: '0.8rem',
          color: 'var(--text-muted)',
          lineHeight: '1.6',
        }}>
          <strong>Demo credentials:</strong><br />
          User &nbsp;— <code>arsh_jaiswal</code> / <code>password123</code><br />
          Admin — <code>admin</code> / <code>admin123</code>
        </div>
      </div>
    </div>
  );
}

export default LoginPage;
