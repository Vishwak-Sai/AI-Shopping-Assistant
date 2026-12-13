import React, { useState, useEffect, useRef } from 'react';
import { Link } from 'react-router-dom';
import { chatbotAPI, cartAPI } from '../api';
import './ChatBot.css';

export default function ChatBot({ isOpen, setIsOpen, initialPrompt, setInitialPrompt, showToast }) {
  const [messages, setMessages] = useState([
    {
      sender: 'ASSISTANT',
      content: "Hello! 👋 I'm your **Personal AI Shopping Assistant**.\n\nI can help you find traditional outfits for weddings, compare dresses, guide size & fit, track orders, and curate within your budget!\n\nWhat are you shopping for today?",
      suggestedReplies: [
        "👗 Wedding dress under ₹5000",
        "👔 Interview formal shirts",
        "✨ Banarasi saree in red",
        "📏 What size fits 38 chest?",
        "📦 Where is my order?"
      ],
      createdAt: new Date().toISOString()
    }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [language, setLanguage] = useState('en');
  const [conversationContext, setConversationContext] = useState({});
  const [isListening, setIsListening] = useState(false);
  const [comparisonModalData, setComparisonModalData] = useState(null);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, loading]);

  // Handle external prompt triggers (e.g. from buttons on product page)
  useEffect(() => {
    if (initialPrompt && initialPrompt.trim()) {
      handleSendMessage(null, initialPrompt);
      if (setInitialPrompt) setInitialPrompt('');
    }
  }, [initialPrompt]);

  const handleSendMessage = async (e, customText = null) => {
    if (e) e.preventDefault();
    const query = customText || input;
    if (!query || !query.trim() || loading) return;

    const userMessage = {
      sender: 'USER',
      content: query,
      createdAt: new Date().toISOString(),
    };

    setMessages((prev) => [...prev, userMessage]);
    setInput('');
    setLoading(true);

    try {
      // Build history for context
      const history = messages.slice(-6).map((m) => ({
        sender: m.sender,
        content: m.content,
      }));

      const res = await chatbotAPI.sendMessage(query, conversationContext, language, history);

      setConversationContext(res.context || {});

      const botMessage = {
        sender: 'ASSISTANT',
        content: res.message,
        products: res.products || [],
        comparisonData: res.comparisonData || null,
        extractedRequirements: res.extractedRequirements || null,
        suggestedReplies: res.suggestedQuickReplies || [],
        clarifyingQuestions: res.clarifyingQuestions || [],
        createdAt: new Date().toISOString(),
      };

      setMessages((prev) => [...prev, botMessage]);
    } catch (err) {
      console.error('Chatbot error:', err);
      setMessages((prev) => [
        ...prev,
        {
          sender: 'ASSISTANT',
          content: "I'm having a brief issue connecting to the styling server. You can try asking again or browse our collections directly!",
          createdAt: new Date().toISOString(),
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleAddToCart = async (product) => {
    try {
      await cartAPI.addToCart(product.id, 1);
      if (showToast) {
        showToast(`Added ${product.name} to cart!`);
      } else {
        alert(`Added ${product.name} to cart!`);
      }
    } catch (err) {
      alert(err.message || 'Please log in to add items to your cart.');
    }
  };

  const handleClearChat = async () => {
    try {
      await chatbotAPI.clearSession();
    } catch (e) {}
    setConversationContext({});
    setMessages([
      {
        sender: 'ASSISTANT',
        content: "Chat session refreshed! How can I assist with your shopping today?",
        suggestedReplies: [
          "👗 Wedding dress under ₹5000",
          "👔 Interview formal shirts",
          "✨ Traditional Sarees",
          "📦 Where is my order?"
        ],
        createdAt: new Date().toISOString(),
      },
    ]);
  };

  const handleVoiceInput = () => {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
      alert('Speech recognition is not supported in this browser. Please type your message.');
      return;
    }

    const recognition = new SpeechRecognition();
    recognition.lang = language === 'hi' ? 'hi-IN' : language === 'ta' ? 'ta-IN' : language === 'te' ? 'te-IN' : 'en-IN';
    recognition.interimResults = false;

    recognition.onstart = () => setIsListening(true);
    recognition.onend = () => setIsListening(false);
    recognition.onerror = () => setIsListening(false);

    recognition.onresult = (event) => {
      const transcript = event.results[0][0].transcript;
      setInput(transcript);
      handleSendMessage(null, transcript);
    };

    recognition.start();
  };

  return (
    <>
      {/* Floating Action Button */}
      <div className="chatbot-fab-container">
        {!isOpen && (
          <div className="chatbot-floating-tooltip fade-in" onClick={() => setIsOpen(true)}>
            <span>👋 Looking for traditional wedding wear or size advice? <strong>Ask AI!</strong></span>
          </div>
        )}

        <button
          className={`chatbot-toggle-fab ${isOpen ? 'active' : ''}`}
          onClick={() => setIsOpen(!isOpen)}
          aria-label="Toggle AI Shopping Assistant"
        >
          {isOpen ? (
            <span className="fab-icon">✕</span>
          ) : (
            <>
              <span className="fab-icon">🤖</span>
              <span className="fab-pulse"></span>
            </>
          )}
        </button>
      </div>

      {/* Chatbot Window */}
      {isOpen && (
        <div className="chatbot-window fade-in">
          {/* Header */}
          <div className="chatbot-header">
            <div className="header-info">
              <div className="bot-avatar">✨</div>
              <div>
                <h3 className="bot-name">AURA AI Assistant</h3>
                <div className="bot-status">
                  <span className="status-dot"></span>
                  <span>Live Fashion Stylist & Orders</span>
                </div>
              </div>
            </div>

            <div className="header-controls">
              {/* Language Selector */}
              <select
                value={language}
                onChange={(e) => setLanguage(e.target.value)}
                className="lang-select"
                title="Select Conversation Language"
              >
                <option value="en">English</option>
                <option value="hi">हिंदी (Hindi)</option>
                <option value="ta">தமிழ் (Tamil)</option>
                <option value="te">తెలుగు (Telugu)</option>
              </select>

              <button onClick={handleClearChat} className="icon-control-btn" title="Clear Chat History">
                🔄
              </button>
              <button onClick={() => setIsOpen(false)} className="icon-control-btn close" title="Close">
                ✕
              </button>
            </div>
          </div>

          {/* Active Context Requirements Pill Ribbon */}
          {conversationContext && Object.keys(conversationContext).length > 0 && (
            <div className="context-pills-bar">
              <span className="context-label">Active Filters:</span>
              {conversationContext.occasion && (
                <span className="context-pill">Occasion: {conversationContext.occasion}</span>
              )}
              {conversationContext.category && (
                <span className="context-pill">Category: {conversationContext.category}</span>
              )}
              {conversationContext.budget && (
                <span className="context-pill">Budget: ≤ ₹{conversationContext.budget}</span>
              )}
              {conversationContext.color && (
                <span className="context-pill">Color: {conversationContext.color}</span>
              )}
              {conversationContext.gender && (
                <span className="context-pill">Gender: {conversationContext.gender}</span>
              )}
              {conversationContext.size && (
                <span className="context-pill">Size: {conversationContext.size}</span>
              )}
            </div>
          )}

          {/* Messages Container */}
          <div className="chatbot-messages">
            {messages.map((msg, idx) => (
              <div key={idx} className={`message-row ${msg.sender.toLowerCase()}`}>
                {msg.sender === 'ASSISTANT' && <div className="msg-avatar">🤖</div>}

                <div className="message-content-wrapper">
                  {/* Text Message */}
                  <div className="message-bubble">
                    <div className="bubble-text">
                      {msg.content.split('\n').map((line, lIdx) => (
                        <p key={lIdx}>
                          {line.split('**').map((part, pIdx) =>
                            pIdx % 2 === 1 ? <strong key={pIdx}>{part}</strong> : part
                          )}
                        </p>
                      ))}
                    </div>
                  </div>

                  {/* Clarifying Questions */}
                  {msg.clarifyingQuestions && msg.clarifyingQuestions.length > 0 && (
                    <div className="clarifying-box">
                      <p className="clarifying-title">💡 To give you the best recommendation:</p>
                      {msg.clarifyingQuestions.map((q, qIdx) => (
                        <div key={qIdx} className="clarifying-item">
                          • {q}
                        </div>
                      ))}
                    </div>
                  )}

                  {/* Products Grid inside Chat */}
                  {msg.products && msg.products.length > 0 && (
                    <div className="chat-products-scroll">
                      {msg.products.map((product) => (
                        <div key={product.id} className="chat-product-card">
                          <div className="chat-prod-img-wrap">
                            <img src={product.imageUrl} alt={product.name} />
                            {product.discountPercentage > 0 && (
                              <span className="chat-discount-badge">-{product.discountPercentage}%</span>
                            )}
                          </div>
                          <div className="chat-prod-info">
                            <h4 className="chat-prod-title">{product.name}</h4>
                            <div className="chat-prod-meta">
                              <span className="chat-prod-price">₹{product.price}</span>
                              <span className="chat-prod-rating">⭐ {product.rating}</span>
                            </div>
                            <div className="chat-prod-tags">
                              <span className="chat-mini-tag">{product.material || product.category}</span>
                              <span className="chat-mini-tag">{product.color}</span>
                            </div>
                            <div className="chat-prod-actions">
                              <button
                                onClick={() => handleAddToCart(product)}
                                className="chat-btn cart"
                              >
                                🛒 Add to Cart
                              </button>
                              <Link
                                to={`/product/${product.id}`}
                                className="chat-btn view"
                                onClick={() => setIsOpen(false)}
                              >
                                View
                              </Link>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}

                  {/* Quick Action Suggestion Replies */}
                  {msg.suggestedReplies && msg.suggestedReplies.length > 0 && idx === messages.length - 1 && (
                    <div className="quick-replies-list">
                      {msg.suggestedReplies.map((reply, rIdx) => (
                        <button
                          key={rIdx}
                          onClick={() => handleSendMessage(null, reply)}
                          className="quick-reply-pill"
                        >
                          {reply}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            ))}

            {loading && (
              <div className="message-row assistant">
                <div className="msg-avatar">🤖</div>
                <div className="typing-indicator">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
            )}
            <div ref={messagesEndRef} />
          </div>

          {/* Input Form */}
          <form onSubmit={handleSendMessage} className="chatbot-input-bar">
            <button
              type="button"
              onClick={handleVoiceInput}
              className={`voice-btn ${isListening ? 'listening' : ''}`}
              title="Voice Search"
            >
              🎤
            </button>

            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder={
                language === 'hi'
                  ? 'शादी, पार्टी, या बजट के कपड़े पूछें...'
                  : language === 'ta'
                  ? 'ஆடைகள் அல்லது ஆர்டர்கள் பற்றி கேளுங்கள்...'
                  : language === 'te'
                  ? 'దుస్తులు లేదా ఆర్డర్ల గురించి అడగండి...'
                  : 'Ask about wedding dresses, size fit, order status...'
              }
              disabled={loading}
            />

            <button
              type="submit"
              disabled={loading || !input.trim()}
              className="send-message-btn"
            >
              ➤
            </button>
          </form>
        </div>
      )}
    </>
  );
}
