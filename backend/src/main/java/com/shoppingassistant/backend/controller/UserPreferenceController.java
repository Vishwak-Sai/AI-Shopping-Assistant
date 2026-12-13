package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.UserPreference;
import com.shoppingassistant.backend.service.JwtService;
import com.shoppingassistant.backend.service.UserPreferenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preferences")
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;
    private final JwtService jwtService;

    public UserPreferenceController(
            UserPreferenceService userPreferenceService,
            JwtService jwtService) {
        this.userPreferenceService = userPreferenceService;
        this.jwtService = jwtService;
    }

    // ==============================
    // GET USER PREFERENCES
    // GET /api/preferences
    // ==============================
    @GetMapping
    public ResponseEntity<?> getPreferences(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity
                        .status(401)
                        .body("Unauthorized: JWT token required");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            return userPreferenceService
                    .getPreferences(userId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());

        } catch (Exception e) {
            return ResponseEntity
                    .status(401)
                    .body("Unauthorized: Invalid token");
        }
    }

    // ==============================
    // CREATE OR UPDATE PREFERENCES
    // POST /api/preferences
    // PUT /api/preferences
    // ==============================
    @PostMapping
    public ResponseEntity<?> createOrUpdatePreferences(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader,

            @RequestBody UserPreference preference) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity
                        .status(401)
                        .body("Unauthorized: JWT token required");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            UserPreference saved =
                    userPreferenceService.savePreferences(
                            userId,
                            preference
                    );

            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            if (e.getMessage().contains("User not found")) {
                return ResponseEntity
                        .status(404)
                        .body("User not found");
            }
            return ResponseEntity
                    .status(401)
                    .body("Unauthorized: " + e.getMessage());
        }
    }

    @PutMapping
    public ResponseEntity<?> updatePreferences(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader,

            @RequestBody UserPreference preference) {

        return createOrUpdatePreferences(authHeader, preference);
    }

    // ==============================
    // DELETE PREFERENCES
    // DELETE /api/preferences
    // ==============================
    @DeleteMapping
    public ResponseEntity<?> deletePreferences(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity
                        .status(401)
                        .body("Unauthorized: JWT token required");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            userPreferenceService.deletePreferences(userId);

            return ResponseEntity.ok(
                    "Preferences deleted successfully"
            );

        } catch (Exception e) {
            return ResponseEntity
                    .status(401)
                    .body("Unauthorized: " + e.getMessage());
        }
    }
}
