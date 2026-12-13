import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import './App.css';
import Navbar from './components/Navbar';
import Login from './pages/Login';
import Register from './pages/Register';
import ProductListing from './pages/ProductListing';
import ProductDetail from './pages/ProductDetail';
import Cart from './pages/Cart';
import Wishlist from './pages/Wishlist';
import Checkout from './pages/Checkout';
import Orders from './pages/Orders';
import ChatBot from './components/ChatBot';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [user, setUser] = useState(null);
  const [cartCount, setCartCount] = useState(0);
  const [wishlistCount, setWishlistCount] = useState(0);
  const [toastMessage, setToastMessage] = useState('');
  const [chatbotOpen, setChatbotOpen] = useState(false);
  const [chatbotPrompt, setChatbotPrompt] = useState('');

  useEffect(() => {
    // Check if user is logged in
    const token = localStorage.getItem('authToken');
    if (token) {
      setIsAuthenticated(true);
    }
  }, []);

  const showToast = (msg) => {
    setToastMessage(msg);
    setTimeout(() => setToastMessage(''), 3000);
  };

  const openAIChatWithPrompt = (promptText) => {
    setChatbotPrompt(promptText);
    setChatbotOpen(true);
  };

  const handleLogout = () => {
    localStorage.removeItem('authToken');
    setIsAuthenticated(false);
    setUser(null);
    showToast('Logged out successfully');
  };

  return (
    <Router>
      <div className="app-wrapper">
        <Navbar 
          isAuthenticated={isAuthenticated} 
          onLogout={handleLogout}
          cartCount={cartCount}
          wishlistCount={wishlistCount}
          onOpenChat={() => setChatbotOpen(true)}
        />

        <main className="main-content">
          <Routes>
            <Route 
              path="/" 
              element={<ProductListing showToast={showToast} onAskAI={openAIChatWithPrompt} />} 
            />
            <Route 
              path="/product/:id" 
              element={<ProductDetail showToast={showToast} onAskAI={openAIChatWithPrompt} />} 
            />
            <Route 
              path="/login" 
              element={
                isAuthenticated ? <Navigate to="/" /> : <Login setIsAuthenticated={setIsAuthenticated} setUser={setUser} showToast={showToast} />
              } 
            />
            <Route 
              path="/register" 
              element={
                isAuthenticated ? <Navigate to="/" /> : <Register setIsAuthenticated={setIsAuthenticated} showToast={showToast} />
              } 
            />
            <Route 
              path="/cart" 
              element={
                isAuthenticated ? <Cart showToast={showToast} onAskAI={openAIChatWithPrompt} /> : <Navigate to="/login" />
              } 
            />
            <Route 
              path="/wishlist" 
              element={
                isAuthenticated ? <Wishlist showToast={showToast} onAskAI={openAIChatWithPrompt} /> : <Navigate to="/login" />
              } 
            />
            <Route 
              path="/checkout" 
              element={
                isAuthenticated ? <Checkout showToast={showToast} /> : <Navigate to="/login" />
              } 
            />
            <Route 
              path="/orders" 
              element={
                isAuthenticated ? <Orders showToast={showToast} onAskAI={openAIChatWithPrompt} /> : <Navigate to="/login" />
              } 
            />
          </Routes>
        </main>

        {/* Global AI Chatbot Assistant available on all pages for all users */}
        <ChatBot 
          isOpen={chatbotOpen} 
          setIsOpen={setChatbotOpen} 
          initialPrompt={chatbotPrompt}
          setInitialPrompt={setChatbotPrompt}
          showToast={showToast}
        />

        {/* Global Toast Notification */}
        {toastMessage && (
          <div className="global-toast fade-in">
            <span>✨ {toastMessage}</span>
          </div>
        )}

        {/* Footer */}
        <footer className="app-footer">
          <div className="footer-content">
            <div className="footer-brand">
              <h3>🛍️ AURA Fashion</h3>
              <p>Next-Generation Conversational Shopping Assistant powered by Spring Boot & React.</p>
            </div>
            <div className="footer-links">
              <div className="footer-col">
                <h4>Collections</h4>
                <a href="#wedding">Wedding & Festive</a>
                <a href="#formal">Office & Interviews</a>
                <a href="#party">Party & Cocktail</a>
                <a href="#casual">Daily Casuals</a>
              </div>
              <div className="footer-col">
                <h4>AI Assistant</h4>
                <button onClick={() => openAIChatWithPrompt("What should I wear for sister's wedding under 5000?")}>Wedding Styling</button>
                <button onClick={() => openAIChatWithPrompt("Find me interview formal shirts under 1500")}>Interview Outfits</button>
                <button onClick={() => openAIChatWithPrompt("What size should I choose?")}>Size & Fit Calculator</button>
                <button onClick={() => openAIChatWithPrompt("Where is my order?")}>Order Tracking</button>
              </div>
            </div>
          </div>
          <div className="footer-bottom">
            <p>© 2026 AURA Fashion AI. All rights reserved.</p>
          </div>
        </footer>
      </div>
    </Router>
  );
}

export default App;
