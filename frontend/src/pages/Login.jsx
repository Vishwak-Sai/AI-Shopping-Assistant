import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authAPI } from '../api';
import './Auth.css';

export default function Login({ setIsAuthenticated, setUser, showToast }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const response = await authAPI.login(email, password);
      localStorage.setItem('authToken', response.token);
      setIsAuthenticated(true);
      if (setUser) setUser(response.user);
      if (showToast) showToast(`Welcome back, ${response.user?.name || 'Shopper'}! 👋`);
      navigate('/');
    } catch (err) {
      setError(err.message || 'Login failed. Please verify credentials or register.');
    } finally {
      setLoading(false);
    }
  };

  const handleDemoFill = () => {
    setEmail('shopper@aura.com');
    setPassword('Password123#');
  };

  return (
    <div className="auth-container fade-in">
      <div className="auth-card">
        <div className="auth-header">
          <span className="auth-icon">✨</span>
          <h2>Welcome to AURA</h2>
          <p>Sign in to access your personal AI stylist, orders, and wishlist.</p>
        </div>

        {error && <div className="error-message">{error}</div>}

        <form onSubmit={handleLogin} className="auth-form">
          <div className="form-group">
            <label>Email Address</label>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              placeholder="e.g. priya@example.com"
            />
          </div>

          <div className="form-group">
            <label>Password</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="Enter your password"
            />
          </div>

          <button type="submit" disabled={loading} className="submit-btn">
            {loading ? 'Authenticating...' : 'Sign In ➤'}
          </button>
        </form>

        <div className="demo-credentials-box">
          <p>Quick Demo Credentials:</p>
          <button onClick={handleDemoFill} type="button" className="btn-demo-fill">
            ⚡ Fill Demo Credentials
          </button>
        </div>

        <p className="auth-link">
          New to AURA Fashion? <Link to="/register">Create an account</Link>
        </p>
      </div>
    </div>
  );
}
