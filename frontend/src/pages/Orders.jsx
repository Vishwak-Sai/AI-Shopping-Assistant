import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { orderAPI } from '../api';
import './Orders.css';

export default function Orders({ showToast, onAskAI }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      const data = await orderAPI.getOrders();
      setOrders(data || []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCancelOrder = async (orderId) => {
    if (window.confirm('Are you sure you want to cancel this order? Instant refund will be processed.')) {
      try {
        await orderAPI.cancelOrder(orderId);
        fetchOrders();
        if (showToast) showToast(`Order #${orderId} has been cancelled`);
      } catch (err) {
        alert('Error: ' + err.message);
      }
    }
  };

  if (loading) return <div className="loading">Loading your order history...</div>;
  if (error) return <div className="error">{error}</div>;

  if (orders.length === 0) {
    return (
      <div className="empty-orders-container fade-in">
        <div className="empty-pkg-icon">📦</div>
        <h1>No Orders Placed Yet</h1>
        <p>Your previous orders and shipment tracking will appear here once you make a purchase.</p>
        <div className="orders-empty-actions">
          <Link to="/" className="btn-browse-orders">Start Shopping</Link>
          <button 
            onClick={() => onAskAI && onAskAI("Find traditional wedding wear under 5000")} 
            className="btn-ai-orders"
          >
            ✨ Ask AI Stylist For Recommendations
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="orders-page fade-in">
      <div className="orders-header-row">
        <div>
          <h1>My Orders & Deliveries</h1>
          <p className="orders-subtitle">Track your packages, download invoices, or initiate returns & size exchanges.</p>
        </div>
        <button 
          onClick={() => onAskAI && onAskAI("Where is my order and how does 14-day return work?")} 
          className="ai-orders-help-btn"
        >
          🤖 Ask AI About My Orders & Returns
        </button>
      </div>

      <div className="orders-list-wrapper">
        {orders.map((order) => {
          const isDelivered = order.status === 'DELIVERED';
          const isPending = order.status === 'PENDING' || order.status === 'CONFIRMED';
          const isCancelled = order.status === 'CANCELLED';

          return (
            <div key={order.id} className="order-history-card">
              {/* Order Top Bar */}
              <div className="order-card-header">
                <div className="order-header-left">
                  <div>
                    <span className="order-meta-label">ORDER PLACED</span>
                    <span className="order-meta-val">
                      {order.createdAt ? new Date(order.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' }) : 'Recently'}
                    </span>
                  </div>
                  <div>
                    <span className="order-meta-label">TOTAL AMOUNT</span>
                    <span className="order-meta-val price">₹{Number(order.totalPrice).toLocaleString()}</span>
                  </div>
                  <div>
                    <span className="order-meta-label">SHIP TO</span>
                    <span className="order-meta-val">
                      {order.shippingAddress ? `${order.shippingAddress.city}, ${order.shippingAddress.state}` : 'Primary Address'}
                    </span>
                  </div>
                </div>

                <div className="order-header-right">
                  <span className="order-id-badge">Order ID: #{order.id}</span>
                  <span className={`status-pill ${order.status.toLowerCase()}`}>
                    {order.status}
                  </span>
                </div>
              </div>

              {/* Status Tracking Step Indicator */}
              {!isCancelled && (
                <div className="order-tracking-timeline">
                  <div className="timeline-step active">
                    <span className="step-dot">✓</span>
                    <span className="step-text">Confirmed</span>
                  </div>
                  <div className="timeline-line active"></div>
                  <div className="timeline-step active">
                    <span className="step-dot">✓</span>
                    <span className="step-text">Processing</span>
                  </div>
                  <div className={`timeline-line ${isDelivered ? 'active' : ''}`}></div>
                  <div className={`timeline-step ${isDelivered ? 'active' : ''}`}>
                    <span className="step-dot">{isDelivered ? '✓' : '🚚'}</span>
                    <span className="step-text">{isDelivered ? 'Delivered' : 'On the way (2-3 Days)'}</span>
                  </div>
                </div>
              )}

              {/* Items in this Order */}
              <div className="order-items-list">
                {order.items?.map((item) => (
                  <div key={item.id} className="order-item-row">
                    <img 
                      src={item.product?.imageUrl || 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=200'} 
                      alt={item.product?.name} 
                      className="order-item-thumb"
                    />

                    <div className="order-item-details">
                      <Link to={`/product/${item.product?.id}`} className="order-item-title">
                        {item.product?.name || 'Fashion Item'}
                      </Link>
                      <p className="order-item-sub">
                        Category: <strong>{item.product?.category || 'Traditional Wear'}</strong> • Size: <strong>{item.product?.size || 'M'}</strong>
                      </p>
                      <p className="order-item-qty">
                        Quantity: <strong>{item.quantity}</strong> × ₹{Number(item.price).toLocaleString()}
                      </p>
                    </div>

                    <div className="order-item-actions">
                      <Link to={`/product/${item.product?.id}`} className="item-action-btn view">
                        Buy Again
                      </Link>
                      <button 
                        onClick={() => onAskAI && onAskAI(`How do I exchange size or return the item "${item.product?.name}" from Order #${order.id}?`)}
                        className="item-action-btn return"
                      >
                        🔄 Return / Exchange
                      </button>
                    </div>
                  </div>
                ))}
              </div>

              {/* Card Footer */}
              <div className="order-card-footer">
                {isPending && (
                  <button 
                    onClick={() => handleCancelOrder(order.id)}
                    className="btn-cancel-order"
                  >
                    Cancel Order
                  </button>
                )}
                <button 
                  onClick={() => onAskAI && onAskAI(`What is the live tracking status for Order #${order.id}?`)}
                  className="btn-track-ai"
                >
                  ✨ Live AI Tracking
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
