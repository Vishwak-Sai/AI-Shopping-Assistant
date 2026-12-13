package com.shoppingassistant.backend.controller;

import com.shoppingassistant.backend.entity.Address;
import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.repository.AddressRepository;
import com.shoppingassistant.backend.repository.AppUserRepository;
import com.shoppingassistant.backend.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressRepository addressRepository;
    private final AppUserRepository appUserRepository;
    private final JwtService jwtService;

    public AddressController(
            AddressRepository addressRepository,
            AppUserRepository appUserRepository,
            JwtService jwtService) {
        this.addressRepository = addressRepository;
        this.appUserRepository = appUserRepository;
        this.jwtService = jwtService;
    }

    // ==============================
    // GET USER ADDRESSES
    // GET /api/addresses
    // ==============================
    @GetMapping
    public ResponseEntity<?> getUserAddresses(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            List<Address> addresses = addressRepository.findByUserId(userId);
            return ResponseEntity.ok(addresses);

        } catch (Exception e) {
            return ResponseEntity.status(401).body("Unauthorized: " + e.getMessage());
        }
    }

    // ==============================
    // ADD ADDRESS
    // POST /api/addresses
    // ==============================
    @PostMapping
    public ResponseEntity<?> addAddress(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Address address) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            AppUser user = appUserRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            address.setUser(user);
            address.setCreatedAt(LocalDateTime.now());

            if (address.getIsDefault() == null) {
                address.setIsDefault(false);
            }

            Address savedAddress = addressRepository.save(address);
            return ResponseEntity.ok(savedAddress);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // UPDATE ADDRESS
    // PUT /api/addresses/{addressId}
    // ==============================
    @PutMapping("/{addressId}")
    public ResponseEntity<?> updateAddress(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long addressId,
            @RequestBody Address updatedAddress) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Address address = addressRepository.findById(addressId)
                    .orElseThrow(() -> new RuntimeException("Address not found"));

            if (!address.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden: Address does not belong to this user");
            }

            address.setStreet(updatedAddress.getStreet());
            address.setCity(updatedAddress.getCity());
            address.setState(updatedAddress.getState());
            address.setZipCode(updatedAddress.getZipCode());
            address.setCountry(updatedAddress.getCountry());
            address.setPhoneNumber(updatedAddress.getPhoneNumber());

            Address savedAddress = addressRepository.save(address);
            return ResponseEntity.ok(savedAddress);

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }

    // ==============================
    // DELETE ADDRESS
    // DELETE /api/addresses/{addressId}
    // ==============================
    @DeleteMapping("/{addressId}")
    public ResponseEntity<?> deleteAddress(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long addressId) {

        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Unauthorized");
            }

            String token = authHeader.substring(7);
            Long userId = jwtService.extractUserId(token);

            Address address = addressRepository.findById(addressId)
                    .orElseThrow(() -> new RuntimeException("Address not found"));

            if (!address.getUser().getId().equals(userId)) {
                return ResponseEntity.status(403).body("Forbidden: Address does not belong to this user");
            }

            addressRepository.deleteById(addressId);
            return ResponseEntity.ok("Address deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(400).body("Error: " + e.getMessage());
        }
    }
}
