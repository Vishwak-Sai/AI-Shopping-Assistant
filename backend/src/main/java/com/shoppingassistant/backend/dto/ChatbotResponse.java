package com.shoppingassistant.backend.dto;

import com.shoppingassistant.backend.entity.Product;

import java.util.List;
import java.util.Map;

public class ChatbotResponse {

    private String message;
    private String intent;
    private Map<String, Object> extractedRequirements;
    private List<String> clarifyingQuestions;
    private List<Product> products;
    private Map<String, Object> comparisonData;
    private List<String> suggestedQuickReplies;
    private String language;
    private Map<String, Object> context;

    public ChatbotResponse() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public Map<String, Object> getExtractedRequirements() {
        return extractedRequirements;
    }

    public void setExtractedRequirements(Map<String, Object> extractedRequirements) {
        this.extractedRequirements = extractedRequirements;
    }

    public List<String> getClarifyingQuestions() {
        return clarifyingQuestions;
    }

    public void setClarifyingQuestions(List<String> clarifyingQuestions) {
        this.clarifyingQuestions = clarifyingQuestions;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public Map<String, Object> getComparisonData() {
        return comparisonData;
    }

    public void setComparisonData(Map<String, Object> comparisonData) {
        this.comparisonData = comparisonData;
    }

    public List<String> getSuggestedQuickReplies() {
        return suggestedQuickReplies;
    }

    public void setSuggestedQuickReplies(List<String> suggestedQuickReplies) {
        this.suggestedQuickReplies = suggestedQuickReplies;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }
}
