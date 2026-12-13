const API_BASE_URL = '/api';

// Get token from localStorage
const getToken = () => localStorage.getItem('authToken');

// Generic fetch wrapper
export const apiCall = async (method, endpoint, body = null) => {
  const headers = {
    'Content-Type': 'application/json',
  };

  const token = getToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const options = {
    method,
    headers,
  };

  if (body) {
    options.body = JSON.stringify(body);
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, options);
  
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}));
    throw new Error(errorData.message || `API Error: ${response.status}`);
  }

  return response.json();
};

// AI Chatbot APIs
export const chatbotAPI = {
  sendMessage: (message, context = null, language = 'en', history = []) =>
    apiCall('POST', '/chatbot/message', { message, context, language, history }),

  clearSession: () =>
    apiCall('POST', '/chatbot/clear'),
};

// Auth APIs
export const authAPI = {
  register: (email, password, name) => 
    apiCall('POST', '/auth/register', { email, password, name }),
  
  login: (email, password) => 
    apiCall('POST', '/auth/login', { email, password }),
};

// Product APIs
export const productAPI = {
  getProducts: () => 
    apiCall('GET', '/products'),
  
  getProductById: (id) => 
    apiCall('GET', `/products/${id}`),
  
  searchProducts: (params) => {
    const query = new URLSearchParams(params).toString();
    return apiCall('GET', `/products/search?${query}`);
  },

  advancedSearch: (filters, page = 0, size = 50) => {
    const params = {
      ...filters,
      page,
      size_param: size,
    };
    // remove null/empty params
    Object.keys(params).forEach(k => {
      if (params[k] === null || params[k] === undefined || params[k] === '') {
        delete params[k];
      }
    });
    const query = new URLSearchParams(params).toString();
    return apiCall('GET', `/products/advanced-search?${query}`);
  },
};

// Cart APIs
export const cartAPI = {
  getCart: () => 
    apiCall('GET', '/cart'),
  
  addToCart: (productId, quantity = 1) => 
    apiCall('POST', '/cart/items', { productId, quantity }),
  
  updateCartItem: (cartItemId, quantity) => 
    apiCall('PUT', `/cart/items/${cartItemId}`, { quantity }),
  
  removeFromCart: (cartItemId) => 
    apiCall('DELETE', `/cart/items/${cartItemId}`),
  
  clearCart: () => 
    apiCall('DELETE', '/cart'),
};

// Wishlist APIs
export const wishlistAPI = {
  getWishlist: () => 
    apiCall('GET', '/wishlist'),
  
  addToWishlist: (productId) => 
    apiCall('POST', `/wishlist/${productId}`),
  
  removeFromWishlist: (productId) => 
    apiCall('DELETE', `/wishlist/${productId}`),
  
  checkWishlist: (productId) => 
    apiCall('GET', `/wishlist/${productId}/status`),
};

// Order APIs
export const orderAPI = {
  createOrder: (addressId) => 
    apiCall('POST', '/orders', { addressId }),
  
  getOrders: () => 
    apiCall('GET', '/orders'),
  
  getOrderById: (orderId) => 
    apiCall('GET', `/orders/${orderId}`),
  
  cancelOrder: (orderId) => 
    apiCall('PUT', `/orders/${orderId}/cancel`),
};

// Address APIs
export const addressAPI = {
  getAddresses: () => 
    apiCall('GET', '/addresses'),
  
  addAddress: (address) => 
    apiCall('POST', '/addresses', address),
  
  updateAddress: (addressId, address) => 
    apiCall('PUT', `/addresses/${addressId}`, address),
  
  deleteAddress: (addressId) => 
    apiCall('DELETE', `/addresses/${addressId}`),
};

// Conversation APIs (History)
export const conversationAPI = {
  createConversation: (title) => 
    apiCall('POST', '/conversations', { title }),
  
  getConversations: () => 
    apiCall('GET', '/conversations'),
  
  getConversation: (conversationId) => 
    apiCall('GET', `/conversations/${conversationId}`),
  
  getMessages: (conversationId) => 
    apiCall('GET', `/conversations/${conversationId}/messages`),
  
  deleteConversation: (conversationId) => 
    apiCall('DELETE', `/conversations/${conversationId}`),
};

// Review APIs
export const reviewAPI = {
  createReview: (productId, rating, comment) => 
    apiCall('POST', '/reviews', { productId, rating, comment }),
  
  getProductReviews: (productId) => 
    apiCall('GET', `/reviews/product/${productId}`),
  
  getUserReviews: () => 
    apiCall('GET', '/reviews/user'),
  
  updateReview: (reviewId, rating, comment) => 
    apiCall('PUT', `/reviews/${reviewId}`, { rating, comment }),
  
  deleteReview: (reviewId) => 
    apiCall('DELETE', `/reviews/${reviewId}`),
};

// User Preferences APIs
export const preferencesAPI = {
  getPreferences: () => 
    apiCall('GET', '/preferences'),
  
  savePreferences: (preferences) => 
    apiCall('POST', '/preferences', preferences),
  
  updatePreferences: (preferences) => 
    apiCall('PUT', '/preferences', preferences),
  
  deletePreferences: () => 
    apiCall('DELETE', '/preferences'),
};
