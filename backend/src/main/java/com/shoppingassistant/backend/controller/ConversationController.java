package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Conversation;
import com.shoppingassistant.backend.entity.ConversationMessage;
import com.shoppingassistant.backend.service.ConversationService;
import com.shoppingassistant.backend.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;
    private final JwtService jwtService;

    public ConversationController(ConversationService conversationService, JwtService jwtService) {
        this.conversationService = conversationService;
        this.jwtService = jwtService;
    }

    // ==============================
    // CREATE NEW CONVERSATION
    // POST /api/conversations
    // ==============================
    @PostMapping
    public ResponseEntity<?> createConversation(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Map<String, String> request) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            String title = request.get("title");
            Conversation conversation = conversationService.createConversation(userId, title);

            return ResponseEntity.ok(conversation);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // GET USER CONVERSATIONS
    // GET /api/conversations
    // ==============================
    @GetMapping
    public ResponseEntity<?> getUserConversations(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            List<Conversation> conversations = conversationService.getUserConversations(userId);
            return ResponseEntity.ok(conversations);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // GET CONVERSATION
    // GET /api/conversations/{conversationId}
    // ==============================
    @GetMapping("/{conversationId}")
    public ResponseEntity<?> getConversation(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long conversationId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Conversation conversation = conversationService.getConversation(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));

            if (!conversation.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            return ResponseEntity.ok(conversation);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // GET CONVERSATION MESSAGES
    // GET /api/conversations/{conversationId}/messages
    // ==============================
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<?> getMessages(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long conversationId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Conversation conversation = conversationService.getConversation(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));

            if (!conversation.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            List<ConversationMessage> messages = conversationService.getConversationMessages(conversationId);
            return ResponseEntity.ok(messages);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // DELETE CONVERSATION
    // DELETE /api/conversations/{conversationId}
    // ==============================
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<?> deleteConversation(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long conversationId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Conversation conversation = conversationService.getConversation(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));

            if (!conversation.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden");
            }

            conversationService.deleteConversation(conversationId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Conversation deleted");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }
}
