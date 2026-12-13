package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.dto.ChatbotRequest;
import com.shoppingassistant.backend.dto.ChatbotResponse;
import com.shoppingassistant.backend.service.ChatbotService;
import com.shoppingassistant.backend.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final JwtService jwtService;

    public ChatbotController(ChatbotService chatbotService, JwtService jwtService) {
        this.chatbotService = chatbotService;
        this.jwtService = jwtService;
    }

    // ==============================
    // PROCESS CHATBOT QUERY
    // POST /api/chatbot/message
    // ==============================
    @PostMapping("/message")
    public ResponseEntity<ChatbotResponse> processMessage(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ChatbotRequest request) {

        Long userId = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                userId = jwtService.extractUserId(token);
            } catch (Exception ignored) {
                // Allow guest conversational experience
            }
        }

        ChatbotResponse response = chatbotService.processMessage(request, userId);
        return ResponseEntity.ok(response);
    }

    // ==============================
    // CLEAR CONVERSATION CONTEXT
    // POST /api/chatbot/clear
    // ==============================
    @PostMapping("/clear")
    public ResponseEntity<Map<String, String>> clearSession() {
        Map<String, String> res = new HashMap<>();
        res.put("message", "Chatbot context reset successfully");
        return ResponseEntity.ok(res);
    }
}
