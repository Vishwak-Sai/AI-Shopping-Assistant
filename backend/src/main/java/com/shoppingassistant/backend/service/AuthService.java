package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.dto.LoginRequest;
import com.shoppingassistant.backend.dto.LoginResponse;
import com.shoppingassistant.backend.dto.RegisterRequest;
import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ==============================
    // REGISTER
    // ==============================

    public AppUser register(RegisterRequest request) {

        if (appUserRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException(
                    "Email already registered"
            );
        }

        AppUser user = new AppUser();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        String hashedPassword =
                passwordEncoder.encode(
                        request.getPassword()
                );

        user.setPassword(hashedPassword);

        user.setRole("CUSTOMER");

        return appUserRepository.save(user);
    }

    // ==============================
    // LOGIN
    // ==============================

    public LoginResponse login(LoginRequest request) {

        AppUser user =
                appUserRepository
                        .findByEmail(request.getEmail())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Invalid email or password"
                                )
                        );

        boolean passwordMatches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword()
                );

        if (!passwordMatches) {

            throw new RuntimeException(
                    "Invalid email or password"
            );
        }

        String token =
                jwtService.generateToken(
                        user.getId(),
                        user.getEmail(),
                        user.getRole()
                );

        return new LoginResponse(
                token,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}