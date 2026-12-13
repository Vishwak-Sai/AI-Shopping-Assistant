import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { cartAPI } from '../api';
import './Cart.css';

export default function Cart({ showToast, onAskAI }) {
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [promoCode, setPromoCode] = useState('');
  const [discountAmount, setDiscountAmount] = useState(0);
  const [promoApplied, setPromoApplied] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    fetchCart();
  }, []);

  const fetchCart = async () => {
    try {
      setLoading(true);
      const data = await cartAPI.getCart();
      setCart(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateQuantity = async (cartItemId, newQuantity) => {
    if (newQuantity < 1) return;
    try {
      await cartAPI.updateCartItem(cartItemId, newQuantity);
      fetchCart();
      if (showToast) showToast('Cart updated');
    } catch (err) {
      alert(err.message);
    }
  };

  const handleRemoveItem = async (cartItemId, itemName) => {
    try {
      await cartAPI.removeFromCart(cartItemId);
      fetchCart();
      if (showToast) showToast(`Removed "${itemName}" from cart`);
    } catch (err) {
      alert(err.message);
    }
  };

  const handleApplyPromo = (e) => {
    e.preventDefault();
    if (promoCode.trim().toUpperCase() === 'FESTIVE20') {
      const disc = (cart.totalPrice * 0.2);
      setDiscountAmount(disc);
      setPromoApplied(true);
      if (showToast) showToast('Promo code FESTIVE20 applied! Saved 20% 🎉');
    } else {
      alert('Invalid coupon code. Try "FESTIVE20" for 20% off!');
    }
  };

  if (loading) return <div className="loading">Loading your shopping bag...</div>;
  if (error) return <div className="error">{error}</div>;

  if (!cart || !cart.items || cart.items.length === 0) {
    return (
      <div className="empty-cart-container fade-in">
        <div className="empty-bag-icon">🛍️</div>
        <h1>Your Shopping Bag is Empty</h1>
        <p>Explore our curated festive, wedding, and formal collections and let our AI assistant help you pick something extraordinary.</p>
        <div className="empty-actions">
          <Link to="/" className="btn-continue-shopping">Explore Collections</Link>
          <button 
            onClick={() => onAskAI && onAskAI("Find me top rated wedding outfits under 5000")} 
            className="btn-ai-shop"
          >
            ✨ Ask AI Stylist For Recommendations
          </button>
        </div>
      </div>
    );
  }

  const subtotal = cart.totalPrice || 0;
  const finalTotal = Math.max(0, subtotal - discountAmount);

  return (
    <div className="cart-page fade-in">
      <div className="cart-header-row">
        <h1>Shopping Bag ({cart.items.length} {cart.items.length === 1 ? 'item' : 'items'})</h1>
        <button 
          onClick={() => onAskAI && onAskAI("Can you review my cart and suggest matching accessories or shoes?")} 
          className="ai-cart-suggest-btn"
        >
          🤖 Ask AI to Review My Bag
        </button>
      </div>

      {/* Free Shipping Progress */}
      <div className="shipping-progress-banner">
        <span>🎉 You have unlocked <strong>FREE Express Shipping</strong> on this order!</span>
      </div>

      <div className="cart-layout-grid">
        {/* Left: Cart Items List */}
        <div className="cart-items-section">
          {cart.items.map((item) => (
            <div key={item.id} className="cart-item-card">
              <Link to={`/product/${item.product.id}`} className="item-img-wrap">
                <img src={item.product.imageUrl} alt={item.product.name} />
              </Link>

              <div className="item-details-col">
                <div className="item-brand">{item.product.brand || 'AURA Exclusive'}</div>
                <Link to={`/product/${item.product.id}`} className="item-name">
                  {item.product.name}
                </Link>
                <div className="item-tags">
                  <span>Size: <strong>{item.product.size || 'M'}</strong></span>
                  <span>Color: <strong>{item.product.color || 'Standard'}</strong></span>
                </div>
                <div className="item-price">
                  ₹{Number(item.product.price).toLocaleString()}
                </div>
              </div>

              {/* Quantity Controls */}
              <div className="item-qty-control">
                <button onClick={() => handleUpdateQuantity(item.id, item.quantity - 1)}>-</button>
                <span>{item.quantity}</span>
                <button onClick={() => handleUpdateQuantity(item.id, item.quantity + 1)}>+</button>
              </div>

              {/* Total Item Price */}
              <div className="item-subtotal-price">
                ₹{(item.product.price * item.quantity).toLocaleString()}
              </div>

              {/* Remove */}
              <button
                onClick={() => handleRemoveItem(item.id, item.product.name)}
                className="btn-remove-item"
                title="Remove item"
              >
                ✕
              </button>
            </div>
          ))}
        </div>

        {/* Right: Order Summary Sidebar */}
        <aside className="order-summary-card">
          <h2>Order Summary</h2>

          {/* Coupon Box */}
          <form onSubmit={handleApplyPromo} className="promo-form">
            <input
              type="text"
              placeholder="Promo code (e.g. FESTIVE20)"
              value={promoCode}
              onChange={(e) => setPromoCode(e.target.value)}
              disabled={promoApplied}
            />
            <button type="submit" disabled={promoApplied || !promoCode.trim()} className="apply-promo-btn">
              {promoApplied ? 'Applied ✓' : 'Apply'}
            </button>
          </form>

          <div className="summary-breakdown">
            <div className="summary-line">
              <span>Bag Subtotal</span>
              <span>₹{subtotal.toLocaleString()}</span>
            </div>

            {promoApplied && (
              <div className="summary-line discount">
                <span>Festival Discount (20%)</span>
                <span>-₹{discountAmount.toLocaleString()}</span>
              </div>
            )}

            <div className="summary-line">
              <span>Estimated Delivery</span>
              <span className="free-tag">FREE</span>
            </div>

            <div className="summary-line">
              <span>GST & Taxes (12%)</span>
              <span>Included</span>
            </div>

            <div className="summary-total-line">
              <span>Total Payable</span>
              <span>₹{finalTotal.toLocaleString()}</span>
            </div>
          </div>

          <button onClick={() => navigate('/checkout')} className="btn-proceed-checkout">
            Proceed to Checkout ➤
          </button>

          <div className="cart-reassurances">
            <p>🛡️ 14-day hassle-free doorstep returns</p>
            <p>🔒 256-bit Bank-Grade SSL Secure Checkout</p>
          </div>
        </aside>
      </div>
    </div>
  );
}
