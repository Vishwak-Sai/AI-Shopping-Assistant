import React, { useState, useEffect } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { productAPI, cartAPI, wishlistAPI, reviewAPI } from '../api';
import './ProductDetail.css';

export default function ProductDetail({ showToast, onAskAI }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [selectedSize, setSelectedSize] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isInWishlist, setIsInWishlist] = useState(false);
  const [reviews, setReviews] = useState([]);
  const [showSizeModal, setShowSizeModal] = useState(false);
  const [newReviewRating, setNewReviewRating] = useState(5);
  const [newReviewComment, setNewReviewComment] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);

  useEffect(() => {
    fetchProductDetails();
  }, [id]);

  const fetchProductDetails = async () => {
    try {
      setLoading(true);
      const data = await productAPI.getProductById(id);
      setProduct(data);
      if (data.size) setSelectedSize(data.size);

      // Check wishlist status
      try {
        const wishStatus = await wishlistAPI.checkWishlist(id);
        setIsInWishlist(wishStatus.inWishlist);
      } catch (e) {}

      // Fetch reviews
      try {
        const reviewData = await reviewAPI.getProductReviews(id);
        setReviews(reviewData || []);
      } catch (e) {}
    } catch (err) {
      setError(err.message || 'Product not found');
    } finally {
      setLoading(false);
    }
  };

  const handleAddToCart = async () => {
    try {
      await cartAPI.addToCart(product.id, quantity);
      if (showToast) showToast(`Added ${quantity}x "${product.name}" to cart!`);
    } catch (err) {
      alert(err.message || 'Please log in to add items to your cart.');
    }
  };

  const handleBuyNow = async () => {
    try {
      await cartAPI.addToCart(product.id, quantity);
      navigate('/cart');
    } catch (err) {
      alert(err.message || 'Please log in to proceed to checkout.');
    }
  };

  const handleToggleWishlist = async () => {
    try {
      if (isInWishlist) {
        await wishlistAPI.removeFromWishlist(product.id);
        setIsInWishlist(false);
        if (showToast) showToast('Removed from Wishlist');
      } else {
        await wishlistAPI.addToWishlist(product.id);
        setIsInWishlist(true);
        if (showToast) showToast(`Saved "${product.name}" to Wishlist ❤️`);
      }
    } catch (err) {
      alert(err.message || 'Please log in to save items.');
    }
  };

  const handleAddReview = async (e) => {
    e.preventDefault();
    if (!newReviewComment.trim()) return;
    try {
      setSubmittingReview(true);
      const created = await reviewAPI.createReview(product.id, newReviewRating, newReviewComment);
      setReviews([created, ...reviews]);
      setNewReviewComment('');
      if (showToast) showToast('Review submitted successfully! ⭐');
    } catch (err) {
      alert(err.message || 'Please log in to submit a review.');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) return <div className="loading">Loading outfit details...</div>;
  if (error) return <div className="error">{error}</div>;
  if (!product) return <div className="error">Product not found</div>;

  const savings = product.originalPrice && product.originalPrice > product.price
    ? product.originalPrice - product.price
    : 0;

  return (
    <div className="product-detail-page fade-in">
      {/* Breadcrumb Navigation */}
      <nav className="breadcrumbs">
        <Link to="/">Home</Link>
        <span>/</span>
        <Link to={`/?category=${product.category}`}>{product.category}</Link>
        <span>/</span>
        <span className="current">{product.name}</span>
      </nav>

      {/* Main Product Showcase Grid */}
      <div className="product-detail-grid">
        {/* Left: Gallery Showcase */}
        <div className="gallery-section">
          <div className="main-image-frame">
            <img src={product.imageUrl} alt={product.name} />
            {product.discountPercentage > 0 && (
              <span className="detail-discount-badge">
                SAVE {product.discountPercentage}%
              </span>
            )}
            <button
              onClick={handleToggleWishlist}
              className={`detail-wishlist-heart ${isInWishlist ? 'active' : ''}`}
              title="Save to Wishlist"
            >
              {isInWishlist ? '❤️' : '🤍'}
            </button>
          </div>
        </div>

        {/* Right: Product Attributes & Purchase Controls */}
        <div className="product-summary-section">
          <div className="brand-badge-row">
            <span className="detail-brand">{product.brand || 'AURA Couture'}</span>
            {product.occasion && (
              <span className="detail-occasion-tag">💒 {product.occasion} Wear</span>
            )}
          </div>

          <h1 className="detail-title">{product.name}</h1>

          {/* Rating */}
          <div className="detail-rating-row">
            <div className="stars-badge">
              ⭐ {product.rating || '4.8'}
            </div>
            <span className="review-count">
              {product.reviewCount || 150} Verified Customer Reviews
            </span>
            <span className="rating-divider">•</span>
            <span className="gender-tag">{product.gender || 'Women'}</span>
          </div>

          {/* Price Block */}
          <div className="detail-price-box">
            <div className="price-main-line">
              <span className="price-current">₹{Number(product.price).toLocaleString()}</span>
              {savings > 0 && (
                <>
                  <span className="price-original">₹{Number(product.originalPrice).toLocaleString()}</span>
                  <span className="savings-tag">You Save ₹{Number(savings).toLocaleString()} ({product.discountPercentage}%)</span>
                </>
              )}
            </div>
            <span className="tax-inclusive">Inclusive of all taxes • Free Express Shipping</span>
          </div>

          {/* AI Style Consultation Bar */}
          <div className="ai-consultation-banner">
            <div className="ai-banner-text">
              <strong>✨ AI Shopping Assistant</strong>
              <p>Unsure about occasion styling, matching accessories, or fabric feel?</p>
            </div>
            <button
              onClick={() => onAskAI && onAskAI(`How should I style the ${product.name} for a ${product.occasion || 'celebration'} and what accessories match?`)}
              className="ai-banner-btn"
            >
              Ask AI Stylist ➤
            </button>
          </div>

          {/* Specification Highlights */}
          <div className="spec-table">
            <div className="spec-row">
              <span className="spec-name">Fabric / Material:</span>
              <span className="spec-val"><strong>{product.material || 'Pure Banarasi Silk'}</strong></span>
            </div>
            <div className="spec-row">
              <span className="spec-name">Color:</span>
              <span className="spec-val">{product.color || 'Crimson Red'}</span>
            </div>
            <div className="spec-row">
              <span className="spec-name">Occasion Fit:</span>
              <span className="spec-val">{product.occasion || 'Wedding, Festivals, & Grand Occasions'}</span>
            </div>
            <div className="spec-row">
              <span className="spec-name">Availability:</span>
              <span className={`spec-val stock ${product.stock > 0 ? 'in-stock' : 'out-stock'}`}>
                {product.stock > 0 ? `In Stock (${product.stock} pieces left)` : 'Currently Sold Out'}
              </span>
            </div>
          </div>

          {/* Size Selector */}
          <div className="size-selector-block">
            <div className="size-header-row">
              <label>Select Size:</label>
              <button onClick={() => setShowSizeModal(true)} className="size-guide-link">
                📏 Size & Fit Guide
              </button>
            </div>
            <div className="size-options">
              {['XS', 'S', 'M', 'L', 'XL', 'XXL', 'Free Size'].map((sz) => (
                <button
                  key={sz}
                  onClick={() => setSelectedSize(sz)}
                  className={`size-btn ${selectedSize === sz ? 'active' : ''}`}
                >
                  {sz}
                </button>
              ))}
            </div>
          </div>

          {/* Quantity & Action Buttons */}
          <div className="purchase-actions-block">
            <div className="quantity-counter">
              <button onClick={() => setQuantity(Math.max(1, quantity - 1))}>-</button>
              <span>{quantity}</span>
              <button onClick={() => setQuantity(quantity + 1)}>+</button>
            </div>

            <button
              onClick={handleAddToCart}
              disabled={product.stock === 0}
              className="btn-add-cart"
            >
              🛒 Add to Cart
            </button>

            <button
              onClick={handleBuyNow}
              disabled={product.stock === 0}
              className="btn-buy-now"
            >
              ⚡ Instant Checkout
            </button>
          </div>

          {/* Assurance Perks */}
          <div className="perks-grid">
            <div className="perk-item">
              <span className="perk-icon">🛡️</span>
              <div>
                <strong>14-Day Free Returns</strong>
                <p>Easy doorstep pickup & instant refund</p>
              </div>
            </div>
            <div className="perk-item">
              <span className="perk-icon">🚚</span>
              <div>
                <strong>Free Express Delivery</strong>
                <p>Delivered in 2-3 business days</p>
              </div>
            </div>
            <div className="perk-item">
              <span className="perk-icon">✨</span>
              <div>
                <strong>100% Authentic Quality</strong>
                <p>Direct from certified master artisans</p>
              </div>
            </div>
          </div>

          {/* Product Description */}
          <div className="description-block">
            <h3>Product Overview</h3>
            <p>{product.description}</p>
          </div>
        </div>
      </div>

      {/* Customer Reviews & Feedback Section */}
      <section className="reviews-section">
        <div className="reviews-header">
          <h2>Customer Reviews & Sentiment</h2>
          <button 
            onClick={() => onAskAI && onAskAI(`Summarize customer reviews and feedback for ${product.name}`)}
            className="ai-review-summary-btn"
          >
            🤖 AI Review Summary
          </button>
        </div>

        <div className="reviews-layout">
          {/* Write a Review Box */}
          <div className="add-review-box">
            <h3>Write a Verified Review</h3>
            <form onSubmit={handleAddReview} className="review-form">
              <div className="rating-select-group">
                <label>Your Rating:</label>
                <div className="star-pickers">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <button
                      key={star}
                      type="button"
                      onClick={() => setNewReviewRating(star)}
                      className={`star-pick ${newReviewRating >= star ? 'active' : ''}`}
                    >
                      ★
                    </button>
                  ))}
                </div>
              </div>

              <textarea
                placeholder="Share your thoughts on fabric quality, color accuracy, and fit..."
                value={newReviewComment}
                onChange={(e) => setNewReviewComment(e.target.value)}
                rows="4"
                required
              />

              <button type="submit" disabled={submittingReview} className="submit-review-btn">
                {submittingReview ? 'Submitting...' : 'Post Review'}
              </button>
            </form>
          </div>

          {/* Review List */}
          <div className="reviews-list">
            {reviews.length === 0 ? (
              <div className="review-card">
                <div className="review-top">
                  <strong>Priya Sharma</strong>
                  <span className="review-stars">⭐⭐⭐⭐⭐</span>
                </div>
                <p className="review-body">
                  "Exceeded all expectations! The zari work is breathtaking and looks so regal for my sister's wedding. True to size and super comfortable!"
                </p>
                <span className="review-date">Verified Purchase • 3 days ago</span>
              </div>
            ) : (
              reviews.map((rev) => (
                <div key={rev.id} className="review-card">
                  <div className="review-top">
                    <strong>{rev.user?.name || 'Verified Customer'}</strong>
                    <span className="review-stars">{'⭐'.repeat(rev.rating || 5)}</span>
                  </div>
                  <p className="review-body">{rev.comment}</p>
                  <span className="review-date">
                    {rev.createdAt ? new Date(rev.createdAt).toLocaleDateString() : 'Verified Buyer'}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>
      </section>

      {/* Size Guide Modal Popup */}
      {showSizeModal && (
        <div className="modal-overlay fade-in" onClick={() => setShowSizeModal(false)}>
          <div className="size-modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>📏 Size & Measurement Guide</h3>
              <button onClick={() => setShowSizeModal(false)} className="close-modal-btn">✕</button>
            </div>
            <p className="modal-desc">All measurements are in inches. For traditional sarees, the size is Free Size with unstitched matching blouse fabric.</p>
            <table className="size-table">
              <thead>
                <tr>
                  <th>Size</th>
                  <th>Bust / Chest</th>
                  <th>Waist</th>
                  <th>Hips</th>
                  <th>Standard Fit</th>
                </tr>
              </thead>
              <tbody>
                <tr><td><strong>XS</strong></td><td>34"</td><td>28"</td><td>36"</td><td>Petite / Slim</td></tr>
                <tr><td><strong>S</strong></td><td>36"</td><td>30"</td><td>38"</td><td>Regular Slim</td></tr>
                <tr><td><strong>M</strong></td><td>38"</td><td>32"</td><td>40"</td><td>Standard (Most Popular)</td></tr>
                <tr><td><strong>L</strong></td><td>40"</td><td>34"</td><td>42"</td><td>Relaxed Comfort</td></tr>
                <tr><td><strong>XL</strong></td><td>42"</td><td>36"</td><td>44"</td><td>Generous Fit</td></tr>
                <tr><td><strong>XXL</strong></td><td>44"</td><td>38"</td><td>46"</td><td>Full Silhouette</td></tr>
              </tbody>
            </table>
            <div className="modal-footer">
              <button 
                onClick={() => {
                  setShowSizeModal(false);
                  if (onAskAI) onAskAI("What size should I choose based on my body measurements?");
                }} 
                className="ai-calc-btn"
              >
                ✨ Let AI Calculate My Exact Fit
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
