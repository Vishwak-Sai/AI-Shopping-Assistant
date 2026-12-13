package com.shoppingassistant.backend.dto;

import java.util.List;
import java.util.Map;

public class ChatbotRequest {

    private String message;
    private String language; // "en", "hi", "ta", "te"
    private Long conversationId;
    private Map<String, Object> context; // Stores ongoing filters: category, occasion, budget, color, etc.
    private List<Map<String, String>> history; // Recent turns [{sender: "USER", content: "..."}, ...]

    public ChatbotRequest() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }

    public List<Map<String, String>> getHistory() {
        return history;
    }

    public void setHistory(List<Map<String, String>> history) {
        this.history = history;
    }
}
