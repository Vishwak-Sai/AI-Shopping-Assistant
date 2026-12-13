package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.dto.LoginRequest;
import com.shoppingassistant.backend.dto.LoginResponse;
import com.shoppingassistant.backend.dto.RegisterRequest;
import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ==============================
    // REGISTER
    // POST /api/auth/register
    // ==============================

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegisterRequest request) {

        try {

            AppUser user =
                    authService.register(request);

            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Registration successful",

                            "userId",
                            user.getId(),

                            "name",
                            user.getName(),

                            "email",
                            user.getEmail(),

                            "role",
                            user.getRole()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }

    // ==============================
    // LOGIN
    // POST /api/auth/login
    // ==============================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request) {

        try {

            LoginResponse response =
                    authService.login(request);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(401)
                    .body(
                            Map.of(
                                    "message",
                                    e.getMessage()
                            )
                    );
        }
    }
}