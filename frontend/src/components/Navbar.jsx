import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Navbar.css';

export default function Navbar({ isAuthenticated, onLogout, cartCount = 0, wishlistCount = 0, onOpenChat }) {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const navigate = useNavigate();

  return (
    <header className="navbar-header">
      {/* Top Notification Announcement Bar */}
      <div className="announcement-bar">
        <span>✨ Festive Wedding Season Sale: Up to 50% OFF + Free Express Shipping across India</span>
        <button onClick={onOpenChat} className="top-ai-pill">
          🤖 Need styling help? Ask AI
        </button>
      </div>

      <nav className="navbar-main">
        <div className="navbar-container">
          {/* Logo */}
          <Link to="/" className="navbar-brand">
            <span className="brand-icon">✨</span>
            <div className="brand-text">
              <span className="brand-title">AURA</span>
              <span className="brand-subtitle">AI FASHION</span>
            </div>
          </Link>

          {/* Center Category Links */}
          <div className={`nav-center ${mobileMenuOpen ? 'open' : ''}`}>
            <Link to="/" className="nav-link" onClick={() => setMobileMenuOpen(false)}>
              Discover
            </Link>
            <Link to="/?category=Sarees" className="nav-link" onClick={() => setMobileMenuOpen(false)}>
              Sarees
            </Link>
            <Link to="/?category=Lehengas" className="nav-link" onClick={() => setMobileMenuOpen(false)}>
              Lehengas
            </Link>
            <Link to="/?gender=Women" className="nav-link" onClick={() => setMobileMenuOpen(false)}>
              Women
            </Link>
            <Link to="/?gender=Men" className="nav-link" onClick={() => setMobileMenuOpen(false)}>
              Men
            </Link>
            <Link to="/?occasion=Wedding" className="nav-link highlight" onClick={() => setMobileMenuOpen(false)}>
              💒 Wedding Edit
            </Link>
          </div>

          {/* Right Action Icons & AI Launcher */}
          <div className="nav-actions">
            {/* AI Shopping Assistant Button */}
            <button 
              onClick={onOpenChat} 
              className="ai-assistant-btn"
              title="Chat with your personal AI Stylist"
            >
              <span className="ai-btn-sparkle">✨</span>
              <span className="ai-btn-label">AI Assistant</span>
              <span className="ai-pulse-badge"></span>
            </button>

            {isAuthenticated ? (
              <>
                <Link to="/wishlist" className="action-icon-btn" title="My Wishlist">
                  <span className="icon">❤️</span>
                  <span className="action-text">Wishlist</span>
                </Link>

                <Link to="/cart" className="action-icon-btn" title="Shopping Cart">
                  <span className="icon">🛒</span>
                  <span className="action-text">Cart</span>
                </Link>

                <Link to="/orders" className="action-icon-btn" title="My Orders">
                  <span className="icon">📦</span>
                  <span className="action-text">Orders</span>
                </Link>

                <button onClick={onLogout} className="auth-btn logout" title="Sign Out">
                  Logout
                </button>
              </>
            ) : (
              <div className="guest-auth-group">
                <Link to="/login" className="auth-btn login">Sign In</Link>
                <Link to="/register" className="auth-btn register">Register</Link>
              </div>
            )}

            {/* Mobile Hamburger Toggle */}
            <button 
              className="mobile-toggle-btn"
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
              aria-label="Toggle navigation"
            >
              {mobileMenuOpen ? '✕' : '☰'}
            </button>
          </div>
        </div>
      </nav>
    </header>
  );
}
