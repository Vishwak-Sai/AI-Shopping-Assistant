import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { wishlistAPI, cartAPI } from '../api';
import './Wishlist.css';

export default function Wishlist({ showToast, onAskAI }) {
  const [wishlist, setWishlist] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchWishlist();
  }, []);

  const fetchWishlist = async () => {
    try {
      setLoading(true);
      const data = await wishlistAPI.getWishlist();
      setWishlist(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleRemove = async (productId, name) => {
    try {
      await wishlistAPI.removeFromWishlist(productId);
      fetchWishlist();
      if (showToast) showToast(`Removed "${name}" from Wishlist`);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleMoveToCart = async (product) => {
    try {
      await cartAPI.addToCart(product.id, 1);
      await wishlistAPI.removeFromWishlist(product.id);
      fetchWishlist();
      if (showToast) showToast(`Moved "${product.name}" to your cart! 🛒`);
    } catch (err) {
      alert(err.message);
    }
  };

  if (loading) return <div className="loading">Loading your saved favorites...</div>;
  if (error) return <div className="error">{error}</div>;

  if (!wishlist || !wishlist.products || wishlist.products.length === 0) {
    return (
      <div className="empty-wishlist-container fade-in">
        <div className="empty-heart-icon">🤍</div>
        <h1>Your Wishlist is Empty</h1>
        <p>Save outfits you love for upcoming weddings, festivals, or interviews to keep track of prices and stock.</p>
        <div className="wishlist-empty-actions">
          <Link to="/" className="btn-browse-wishlist">Explore Catalog</Link>
          <button 
            onClick={() => onAskAI && onAskAI("Find me traditional wear recommendations")} 
            className="btn-ai-wishlist"
          >
            ✨ Ask AI for Style Ideas
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="wishlist-page fade-in">
      <div className="wishlist-header">
        <h1>My Saved Wishlist ({wishlist.products.length} {wishlist.products.length === 1 ? 'item' : 'items'})</h1>
        <button 
          onClick={() => onAskAI && onAskAI("Can you compare all the dresses currently in my wishlist and tell me which is best value?")} 
          className="ai-wishlist-compare-btn"
        >
          🤖 Compare Wishlist Items With AI
        </button>
      </div>

      <div className="wishlist-grid">
        {wishlist.products.map(product => (
          <div key={product.id} className="wishlist-card">
            <Link to={`/product/${product.id}`} className="wishlist-img-frame">
              <img src={product.imageUrl} alt={product.name} />
              {product.discountPercentage > 0 && (
                <span className="wishlist-discount">-{product.discountPercentage}%</span>
              )}
            </Link>

            <div className="wishlist-info">
              <span className="wishlist-brand">{product.brand || 'AURA Exclusive'}</span>
              <Link to={`/product/${product.id}`} className="wishlist-title">
                {product.name}
              </Link>

              <div className="wishlist-price-row">
                <span className="wishlist-price">₹{Number(product.price).toLocaleString()}</span>
                {product.originalPrice > product.price && (
                  <span className="wishlist-orig-price">₹{Number(product.originalPrice).toLocaleString()}</span>
                )}
              </div>

              <div className="wishlist-actions">
                <button
                  onClick={() => handleMoveToCart(product)}
                  className="btn-move-cart"
                >
                  🛒 Move to Bag
                </button>
                <button
                  onClick={() => handleRemove(product.id, product.name)}
                  className="btn-remove-wishlist"
                  title="Remove from wishlist"
                >
                  ✕
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
