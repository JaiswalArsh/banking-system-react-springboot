import React from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authAPI } from '../services/api';

function Navbar({ user, setUser }) {
  const navigate = useNavigate();

  const handleLogout = async () => {
    try {
      await authAPI.logout();
    } catch (_) {
      // session may already be expired — proceed anyway
    }
    setUser(null);
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        🏦 Secure<span>Bank</span>
      </div>

      <div className="navbar-links">
        {user?.role === 'ADMIN' ? (
          <Link to="/admin">Admin Panel</Link>
        ) : (
          <>
            <Link to="/dashboard">Dashboard</Link>
            <Link to="/transactions">Transactions</Link>
          </>
        )}

        <span className="navbar-user">
          👤 {user?.fullName || user?.username}
        </span>

        <button className="logout-btn" onClick={handleLogout}>
          Logout
        </button>
      </div>
    </nav>
  );
}

export default Navbar;
