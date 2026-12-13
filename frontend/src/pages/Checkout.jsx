import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { orderAPI, addressAPI, cartAPI } from '../api';
import './Checkout.css';

export default function Checkout({ showToast }) {
  const [addresses, setAddresses] = useState([]);
  const [selectedAddress, setSelectedAddress] = useState(null);
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [processing, setProcessing] = useState(false);
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [newAddress, setNewAddress] = useState({
    street: '',
    city: '',
    state: '',
    zipCode: '',
    country: 'India',
    phoneNumber: '',
  });

  const navigate = useNavigate();

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [addressData, cartData] = await Promise.all([
        addressAPI.getAddresses(),
        cartAPI.getCart(),
      ]);
      setAddresses(addressData || []);
      setCart(cartData);
      if (addressData && addressData.length > 0) {
        setSelectedAddress(addressData[0].id);
      } else {
        setShowAddressForm(true);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleAddAddress = async (e) => {
    e.preventDefault();
    try {
      const added = await addressAPI.addAddress(newAddress);
      setAddresses([added, ...addresses]);
      setSelectedAddress(added.id);
      setShowAddressForm(false);
      if (showToast) showToast('Address saved successfully!');
      setNewAddress({
        street: '',
        city: '',
        state: '',
        zipCode: '',
        country: 'India',
        phoneNumber: '',
      });
    } catch (err) {
      alert('Error: ' + err.message);
    }
  };

  const handlePlaceOrder = async () => {
    if (!selectedAddress) {
      alert('Please select or add a delivery address');
      return;
    }

    try {
      setProcessing(true);
      const order = await orderAPI.createOrder(selectedAddress);
      if (showToast) showToast('Order placed successfully! 🎉');
      navigate('/orders');
    } catch (err) {
      alert('Error placing order: ' + err.message);
    } finally {
      setProcessing(false);
    }
  };

  if (loading) return <div className="loading">Preparing secure checkout...</div>;
  if (error) return <div className="error">{error}</div>;

  return (
    <div className="checkout-page fade-in">
      <div className="checkout-header">
        <h1>Secure Checkout</h1>
        <div className="ssl-badge">🔒 256-bit Encrypted Checkout</div>
      </div>

      <div className="checkout-layout-grid">
        {/* Left Column: Addresses + Payment Methods */}
        <div className="checkout-left-col">
          {/* Section 1: Shipping Address */}
          <section className="checkout-card">
            <div className="card-sec-header">
              <h2>1. Delivery Address</h2>
              {!showAddressForm && addresses.length > 0 && (
                <button onClick={() => setShowAddressForm(true)} className="btn-new-addr">
                  + Add New Address
                </button>
              )}
            </div>

            {addresses.length > 0 && !showAddressForm && (
              <div className="address-options-list">
                {addresses.map((addr) => (
                  <label key={addr.id} className={`address-card-label ${selectedAddress === addr.id ? 'active' : ''}`}>
                    <input
                      type="radio"
                      name="selectedAddress"
                      value={addr.id}
                      checked={selectedAddress === addr.id}
                      onChange={() => setSelectedAddress(addr.id)}
                    />
                    <div className="addr-content">
                      <p className="addr-street"><strong>{addr.street}</strong></p>
                      <p className="addr-city">{addr.city}, {addr.state} - {addr.zipCode}</p>
                      <p className="addr-phone">📞 {addr.phoneNumber} • {addr.country}</p>
                    </div>
                  </label>
                ))}
              </div>
            )}

            {showAddressForm && (
              <form onSubmit={handleAddAddress} className="address-form-grid">
                <div className="form-group full">
                  <label>Street Address / Flat / Building *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Flat 402, Rosewood Heights, MG Road"
                    value={newAddress.street}
                    onChange={(e) => setNewAddress({ ...newAddress, street: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label>City *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Mumbai"
                    value={newAddress.city}
                    onChange={(e) => setNewAddress({ ...newAddress, city: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label>State *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Maharashtra"
                    value={newAddress.state}
                    onChange={(e) => setNewAddress({ ...newAddress, state: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label>PIN / ZIP Code *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. 400001"
                    value={newAddress.zipCode}
                    onChange={(e) => setNewAddress({ ...newAddress, zipCode: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label>Contact Phone Number *</label>
                  <input
                    type="tel"
                    required
                    placeholder="e.g. +91 98765 43210"
                    value={newAddress.phoneNumber}
                    onChange={(e) => setNewAddress({ ...newAddress, phoneNumber: e.target.value })}
                  />
                </div>

                <div className="form-actions-row">
                  <button type="submit" className="btn-save-addr">Save & Deliver Here</button>
                  {addresses.length > 0 && (
                    <button type="button" onClick={() => setShowAddressForm(false)} className="btn-cancel-addr">
                      Cancel
                    </button>
                  )}
                </div>
              </form>
            )}
          </section>

          {/* Section 2: Payment Method */}
          <section className="checkout-card">
            <div className="card-sec-header">
              <h2>2. Payment Method</h2>
            </div>

            <div className="payment-options-grid">
              {[
                { id: 'UPI', label: '⚡ Instant UPI (GPay, PhonePe, Paytm)', desc: 'Fast & secure zero-fee payment' },
                { id: 'CARD', label: '💳 Credit / Debit Card', desc: 'Visa, MasterCard, RuPay, Amex' },
                { id: 'NETBANKING', label: '🏦 Net Banking', desc: 'All major Indian banks supported' },
                { id: 'COD', label: '💵 Cash on Delivery', desc: 'Pay cash or UPI at your doorstep' },
              ].map((pm) => (
                <label key={pm.id} className={`payment-option-card ${paymentMethod === pm.id ? 'active' : ''}`}>
                  <input
                    type="radio"
                    name="paymentMethod"
                    value={pm.id}
                    checked={paymentMethod === pm.id}
                    onChange={() => setPaymentMethod(pm.id)}
                  />
                  <div>
                    <strong>{pm.label}</strong>
                    <p>{pm.desc}</p>
                  </div>
                </label>
              ))}
            </div>
          </section>
        </div>

        {/* Right Column: Order Items & Price Summary */}
        <aside className="checkout-summary-card">
          <h2>Order Breakdown</h2>

          {cart && cart.items && (
            <div className="checkout-items-preview">
              {cart.items.map((item) => (
                <div key={item.id} className="summary-item-row">
                  <img src={item.product?.imageUrl} alt={item.product?.name} />
                  <div className="summary-item-info">
                    <strong>{item.product?.name}</strong>
                    <span>Qty: {item.quantity} × ₹{Number(item.product?.price).toLocaleString()}</span>
                  </div>
                  <div className="summary-item-total">
                    ₹{(item.product?.price * item.quantity).toLocaleString()}
                  </div>
                </div>
              ))}
            </div>
          )}

          <div className="checkout-totals">
            <div className="tot-line">
              <span>Items Total</span>
              <span>₹{cart?.totalPrice?.toLocaleString() || 0}</span>
            </div>
            <div className="tot-line">
              <span>Express Delivery</span>
              <span className="free">FREE</span>
            </div>
            <div className="tot-line">
              <span>GST & Taxes</span>
              <span>Included</span>
            </div>
            <div className="tot-line grand">
              <span>Grand Total</span>
              <span>₹{cart?.totalPrice?.toLocaleString() || 0}</span>
            </div>
          </div>

          <button
            onClick={handlePlaceOrder}
            disabled={processing || !selectedAddress}
            className="btn-confirm-order"
          >
            {processing ? 'Confirming Order...' : `Place Order (₹${cart?.totalPrice?.toLocaleString() || 0}) ➤`}
          </button>

          <div className="checkout-perks">
            <p>🛡️ 14-day doorstep return guarantee</p>
            <p>📦 Shipped via Express Air Courier with tracking</p>
          </div>
        </aside>
      </div>
    </div>
  );
}
