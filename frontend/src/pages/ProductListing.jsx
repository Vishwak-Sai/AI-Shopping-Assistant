import React, { useState, useEffect } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { productAPI, cartAPI, wishlistAPI } from '../api';
import './ProductListing.css';

export default function ProductListing({ showToast, onAskAI }) {
  const [searchParams, setSearchParams] = useSearchParams();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [aiPromptInput, setAiPromptInput] = useState('');
  const [wishlistMap, setWishlistMap] = useState({});

  // Filter States
  const [selectedCategory, setSelectedCategory] = useState(searchParams.get('category') || 'ALL');
  const [selectedOccasion, setSelectedOccasion] = useState(searchParams.get('occasion') || 'ALL');
  const [selectedGender, setSelectedGender] = useState(searchParams.get('gender') || 'ALL');
  const [selectedColor, setSelectedColor] = useState('ALL');
  const [selectedSize, setSelectedSize] = useState('ALL');
  const [maxPrice, setMaxPrice] = useState(12000);
  const [sortBy, setSortBy] = useState('rating');
  const [searchKeyword, setSearchKeyword] = useState('');

  const categories = [
    'ALL', 'Sarees', 'Lehengas', 'Kurtis', 'Salwar Suits', 'Traditional Wear',
    'Dresses', 'Shirts', 'Blazers', 'Jeans', 'T-Shirts', 'Kids Wear', 'Shoes', 'Accessories'
  ];

  const occasions = [
    'ALL', 'Wedding', 'Festival', 'Interview', 'Party', 'Birthday', 'Casual', 'Formal', 'Travel'
  ];

  const colors = [
    { name: 'ALL', code: '#ffffff' },
    { name: 'Red', code: '#ef4444' },
    { name: 'Maroon', code: '#881337' },
    { name: 'Royal Blue', code: '#1d4ed8' },
    { name: 'Emerald Green', code: '#047857' },
    { name: 'Pink', code: '#ec4899' },
    { name: 'Mustard Yellow', code: '#eab308' },
    { name: 'Black', code: '#0f172a' },
    { name: 'White', code: '#f8fafc' },
    { name: 'Purple', code: '#9333ea' }
  ];

  const sizes = ['ALL', 'XS', 'S', 'M', 'L', 'XL', 'XXL', 'Free Size', '32', '34'];

  useEffect(() => {
    fetchProducts();
  }, []);

  // Update filters if URL parameters change
  useEffect(() => {
    if (searchParams.get('category')) setSelectedCategory(searchParams.get('category'));
    if (searchParams.get('occasion')) setSelectedOccasion(searchParams.get('occasion'));
    if (searchParams.get('gender')) setSelectedGender(searchParams.get('gender'));
  }, [searchParams]);

  const fetchProducts = async () => {
    try {
      setLoading(true);
      const data = await productAPI.getProducts();
      setProducts(data);
    } catch (err) {
      setError(err.message || 'Failed to load products');
    } finally {
      setLoading(false);
    }
  };

  const handleAddToCart = async (e, product) => {
    e.preventDefault();
    e.stopPropagation();
    try {
      await cartAPI.addToCart(product.id, 1);
      if (showToast) showToast(`Added "${product.name}" to cart!`);
    } catch (err) {
      alert(err.message || 'Please log in to add items to your cart.');
    }
  };

  const handleToggleWishlist = async (e, product) => {
    e.preventDefault();
    e.stopPropagation();
    try {
      const isSaved = wishlistMap[product.id];
      if (isSaved) {
        await wishlistAPI.removeFromWishlist(product.id);
        setWishlistMap(prev => ({ ...prev, [product.id]: false }));
        if (showToast) showToast(`Removed from Wishlist`);
      } else {
        await wishlistAPI.addToWishlist(product.id);
        setWishlistMap(prev => ({ ...prev, [product.id]: true }));
        if (showToast) showToast(`Saved "${product.name}" to Wishlist ❤️`);
      }
    } catch (err) {
      alert(err.message || 'Please log in to save items to your wishlist.');
    }
  };

  const handleHeroAiSubmit = (e) => {
    e.preventDefault();
    if (!aiPromptInput.trim()) return;
    if (onAskAI) {
      onAskAI(aiPromptInput);
    }
  };

  // Filter & Sort Logic
  const filteredProducts = products.filter(p => {
    // Search keyword
    if (searchKeyword.trim()) {
      const q = searchKeyword.toLowerCase();
      const match = p.name.toLowerCase().includes(q) ||
                    p.description.toLowerCase().includes(q) ||
                    p.category.toLowerCase().includes(q) ||
                    (p.brand && p.brand.toLowerCase().includes(q));
      if (!match) return false;
    }

    // Category
    if (selectedCategory !== 'ALL') {
      if (selectedCategory === 'Traditional Wear') {
        const isTrad = ['Sarees', 'Lehengas', 'Salwar Suits', 'Kurtis', 'Traditional Wear'].includes(p.category);
        if (!isTrad) return false;
      } else if (p.category !== selectedCategory) {
        return false;
      }
    }

    // Occasion
    if (selectedOccasion !== 'ALL' && p.occasion && p.occasion.toLowerCase() !== selectedOccasion.toLowerCase()) {
      return false;
    }

    // Gender
    if (selectedGender !== 'ALL' && p.gender && p.gender !== 'Unisex' && p.gender.toLowerCase() !== selectedGender.toLowerCase()) {
      return false;
    }

    // Color
    if (selectedColor !== 'ALL' && p.color && !p.color.toLowerCase().includes(selectedColor.toLowerCase())) {
      return false;
    }

    // Size
    if (selectedSize !== 'ALL' && p.size && p.size !== selectedSize) {
      return false;
    }

    // Price
    if (p.price > maxPrice) {
      return false;
    }

    return true;
  }).sort((a, b) => {
    if (sortBy === 'priceAsc') return a.price - b.price;
    if (sortBy === 'priceDesc') return b.price - a.price;
    if (sortBy === 'rating') return (b.rating || 0) - (a.rating || 0);
    if (sortBy === 'discount') return (b.discountPercentage || 0) - (a.discountPercentage || 0);
    return 0;
  });

  const resetFilters = () => {
    setSelectedCategory('ALL');
    setSelectedOccasion('ALL');
    setSelectedGender('ALL');
    setSelectedColor('ALL');
    setSelectedSize('ALL');
    setMaxPrice(12000);
    setSearchKeyword('');
    setSearchParams({});
  };

  return (
    <div className="product-listing-page">
      {/* Hero Showcase & Interactive AI Search */}
      <section className="hero-banner">
        <div className="hero-content">
          <span className="hero-tag">✨ Curated by AURA Fashion AI</span>
          <h1 className="hero-title">Elevate Your Style For Every Celebration</h1>
          <p className="hero-subtitle">
            From regal Banarasi bridal silks to sharp boardroom business suits, let our AI stylist find your perfect fit.
          </p>

          {/* Interactive AI Query Bar */}
          <form onSubmit={handleHeroAiSubmit} className="hero-ai-search-bar">
            <span className="ai-icon">🤖</span>
            <input
              type="text"
              value={aiPromptInput}
              onChange={(e) => setAiPromptInput(e.target.value)}
              placeholder="e.g. Find traditional dress for sister's wedding under ₹5000..."
            />
            <button type="submit" className="hero-ai-btn">
              Ask AI Stylist ➤
            </button>
          </form>

          {/* Occasion Quick Shortcut Chips */}
          <div className="occasion-quick-pills">
            <span className="quick-label">Trending Now:</span>
            <button 
              onClick={() => { setSelectedOccasion('Wedding'); setSelectedCategory('Traditional Wear'); }}
              className="quick-pill"
            >
              💒 Sister's Wedding
            </button>
            <button 
              onClick={() => { setSelectedOccasion('Interview'); setSelectedCategory('Shirts'); }}
              className="quick-pill"
            >
              👔 Job Interview
            </button>
            <button 
              onClick={() => { setSelectedOccasion('Festival'); setSelectedCategory('Sarees'); }}
              className="quick-pill"
            >
              🪔 Diwali & Festivals
            </button>
            <button 
              onClick={() => { setSelectedOccasion('Party'); setSelectedCategory('Dresses'); }}
              className="quick-pill"
            >
              🍸 Cocktail Night
            </button>
          </div>
        </div>
      </section>

      {/* Main Content Layout (Sidebar Filters + Products Grid) */}
      <div className="shop-layout">
        {/* Left Filter Sidebar */}
        <aside className="filter-sidebar">
          <div className="filter-header">
            <h3>Filters</h3>
            <button onClick={resetFilters} className="clear-filter-btn">
              Reset All
            </button>
          </div>

          {/* Search Box */}
          <div className="filter-group">
            <label className="filter-title">Search Outfits</label>
            <input
              type="text"
              placeholder="Filter by name or fabric..."
              value={searchKeyword}
              onChange={(e) => setSearchKeyword(e.target.value)}
              className="search-input"
            />
          </div>

          {/* Gender Filter Tabs */}
          <div className="filter-group">
            <label className="filter-title">Gender</label>
            <div className="filter-tabs">
              {['ALL', 'Women', 'Men', 'Kids'].map(g => (
                <button
                  key={g}
                  onClick={() => setSelectedGender(g)}
                  className={`tab-btn ${selectedGender === g ? 'active' : ''}`}
                >
                  {g}
                </button>
              ))}
            </div>
          </div>

          {/* Category Filter */}
          <div className="filter-group">
            <label className="filter-title">Category</label>
            <div className="filter-list">
              {categories.map(cat => (
                <button
                  key={cat}
                  onClick={() => setSelectedCategory(cat)}
                  className={`filter-item-btn ${selectedCategory === cat ? 'active' : ''}`}
                >
                  <span>{cat}</span>
                </button>
              ))}
            </div>
          </div>

          {/* Occasion Filter */}
          <div className="filter-group">
            <label className="filter-title">Occasion</label>
            <div className="filter-list">
              {occasions.map(occ => (
                <button
                  key={occ}
                  onClick={() => setSelectedOccasion(occ)}
                  className={`filter-item-btn ${selectedOccasion === occ ? 'active' : ''}`}
                >
                  <span>{occ}</span>
                </button>
              ))}
            </div>
          </div>

          {/* Price Range Slider */}
          <div className="filter-group">
            <div className="price-label-row">
              <label className="filter-title">Max Budget</label>
              <span className="price-val">₹{maxPrice.toLocaleString()}</span>
            </div>
            <input
              type="range"
              min="500"
              max="12000"
              step="500"
              value={maxPrice}
              onChange={(e) => setMaxPrice(Number(e.target.value))}
              className="range-slider"
            />
            <div className="range-minmax">
              <span>₹500</span>
              <span>₹12,000</span>
            </div>
          </div>

          {/* Color Filter Swatches */}
          <div className="filter-group">
            <label className="filter-title">Color</label>
            <div className="color-swatches-grid">
              {colors.map(col => (
                <button
                  key={col.name}
                  onClick={() => setSelectedColor(col.name)}
                  className={`swatch-btn ${selectedColor === col.name ? 'active' : ''}`}
                  title={col.name}
                >
                  <span className="swatch-circle" style={{ backgroundColor: col.code }}></span>
                  <span className="swatch-name">{col.name}</span>
                </button>
              ))}
            </div>
          </div>

          {/* Size Filter */}
          <div className="filter-group">
            <label className="filter-title">Size</label>
            <div className="size-pills-grid">
              {sizes.map(s => (
                <button
                  key={s}
                  onClick={() => setSelectedSize(s)}
                  className={`size-pill ${selectedSize === s ? 'active' : ''}`}
                >
                  {s}
                </button>
              ))}
            </div>
          </div>
        </aside>

        {/* Product Grid Section */}
        <section className="products-section">
          {/* Top Bar with Count & Sorting */}
          <div className="products-top-bar">
            <div className="results-count">
              Showing <strong>{filteredProducts.length}</strong> fashion items
              {selectedOccasion !== 'ALL' && <span className="active-pill">for {selectedOccasion}</span>}
              {selectedCategory !== 'ALL' && <span className="active-pill">{selectedCategory}</span>}
            </div>

            <div className="sort-wrapper">
              <label>Sort By:</label>
              <select value={sortBy} onChange={(e) => setSortBy(e.target.value)} className="sort-select">
                <option value="rating">Highest Rated ⭐</option>
                <option value="priceAsc">Price: Low to High</option>
                <option value="priceDesc">Price: High to Low</option>
                <option value="discount">Biggest Discount %</option>
              </select>
            </div>
          </div>

          {loading ? (
            <div className="loading">Curating luxury outfits...</div>
          ) : error ? (
            <div className="error">{error}</div>
          ) : filteredProducts.length === 0 ? (
            <div className="no-products-box">
              <div className="no-prod-icon">🛍️</div>
              <h3>No matching products found</h3>
              <p>Try loosening your price or color filters, or let our AI assistant suggest alternatives.</p>
              <div className="no-prod-actions">
                <button onClick={resetFilters} className="reset-btn">Reset All Filters</button>
                <button 
                  onClick={() => onAskAI && onAskAI("Find me traditional clothing options")} 
                  className="ask-ai-alt-btn"
                >
                  ✨ Ask AI for Alternatives
                </button>
              </div>
            </div>
          ) : (
            <div className="products-grid">
              {filteredProducts.map(product => (
                <div key={product.id} className="product-card-wrap">
                  <Link to={`/product/${product.id}`} className="product-card">
                    {/* Image Box */}
                    <div className="product-image-box">
                      <img src={product.imageUrl} alt={product.name} loading="lazy" />
                      
                      {/* Discount Badge */}
                      {product.discountPercentage > 0 && (
                        <span className="discount-pill">
                          {product.discountPercentage}% OFF
                        </span>
                      )}

                      {/* Wishlist Button */}
                      <button
                        onClick={(e) => handleToggleWishlist(e, product)}
                        className={`wishlist-heart-btn ${wishlistMap[product.id] ? 'active' : ''}`}
                        title="Save to Wishlist"
                      >
                        {wishlistMap[product.id] ? '❤️' : '🤍'}
                      </button>

                      {/* Occasion Badge */}
                      {product.occasion && (
                        <span className="occasion-badge">
                          {product.occasion}
                        </span>
                      )}
                    </div>

                    {/* Product Details */}
                    <div className="product-info-box">
                      <div className="prod-brand-row">
                        <span className="brand-name">{product.brand || 'AURA Exclusive'}</span>
                        <div className="rating-pill">
                          ⭐ {product.rating || '4.8'} <span>({product.reviewCount || 120})</span>
                        </div>
                      </div>

                      <h3 className="product-title" title={product.name}>
                        {product.name}
                      </h3>

                      <div className="product-meta-tags">
                        <span className="tag-pill">{product.material || product.category}</span>
                        {product.color && <span className="tag-pill">{product.color}</span>}
                        {product.size && <span className="tag-pill">{product.size}</span>}
                      </div>

                      {/* Price Section */}
                      <div className="price-row">
                        <span className="current-price">₹{Number(product.price).toLocaleString()}</span>
                        {product.originalPrice > product.price && (
                          <span className="original-price">₹{Number(product.originalPrice).toLocaleString()}</span>
                        )}
                      </div>
                    </div>
                  </Link>

                  {/* Card Action Footer */}
                  <div className="card-actions-footer">
                    <button
                      onClick={(e) => handleAddToCart(e, product)}
                      className="add-cart-btn"
                    >
                      🛒 Add to Cart
                    </button>
                    <button
                      onClick={(e) => {
                        e.preventDefault();
                        if (onAskAI) onAskAI(`Tell me why ${product.name} is a good match and how it fits.`);
                      }}
                      className="ai-info-btn"
                      title="Ask AI about this product"
                    >
                      ✨ Ask AI
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
