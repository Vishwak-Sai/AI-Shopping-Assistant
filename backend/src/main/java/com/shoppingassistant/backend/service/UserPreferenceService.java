package com.shoppingassistant.backend.service;

import com.shoppingassistant.backend.entity.AppUser;
import com.shoppingassistant.backend.entity.UserPreference;
import com.shoppingassistant.backend.repository.AppUserRepository;
import com.shoppingassistant.backend.repository.UserPreferenceRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final AppUserRepository appUserRepository;

    public UserPreferenceService(
            UserPreferenceRepository userPreferenceRepository,
            AppUserRepository appUserRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
        this.appUserRepository = appUserRepository;
    }

    // Get user preferences for authenticated user
    public Optional<UserPreference> getPreferences(Long userId) {
        return userPreferenceRepository.findByUserId(userId);
    }

    // Create or update user preferences
    public UserPreference savePreferences(
            Long userId,
            UserPreference preference) {

        // Verify user exists
        AppUser user = appUserRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        // Check if preferences already exist
        Optional<UserPreference> existingPreference =
                userPreferenceRepository.findByUserId(userId);

        UserPreference prefToSave;

        if (existingPreference.isPresent()) {
            // Update existing
            prefToSave = existingPreference.get();
            prefToSave.setPreferredCategories(
                    preference.getPreferredCategories()
            );
            prefToSave.setPreferredColors(
                    preference.getPreferredColors()
            );
            prefToSave.setPreferredBrands(
                    preference.getPreferredBrands()
            );
            prefToSave.setPreferredSizes(
                    preference.getPreferredSizes()
            );
            prefToSave.setPreferredStyle(
                    preference.getPreferredStyle()
            );
            prefToSave.setPreferredOccasions(
                    preference.getPreferredOccasions()
            );
            prefToSave.setMinimumBudget(
                    preference.getMinimumBudget()
            );
            prefToSave.setMaximumBudget(
                    preference.getMaximumBudget()
            );
            prefToSave.setPreferredLanguage(
                    preference.getPreferredLanguage()
            );
        } else {
            // Create new
            prefToSave = new UserPreference();
            prefToSave.setUser(user);
            prefToSave.setPreferredCategories(
                    preference.getPreferredCategories()
            );
            prefToSave.setPreferredColors(
                    preference.getPreferredColors()
            );
            prefToSave.setPreferredBrands(
                    preference.getPreferredBrands()
            );
            prefToSave.setPreferredSizes(
                    preference.getPreferredSizes()
            );
            prefToSave.setPreferredStyle(
                    preference.getPreferredStyle()
            );
            prefToSave.setPreferredOccasions(
                    preference.getPreferredOccasions()
            );
            prefToSave.setMinimumBudget(
                    preference.getMinimumBudget()
            );
            prefToSave.setMaximumBudget(
                    preference.getMaximumBudget()
            );
            prefToSave.setPreferredLanguage(
                    preference.getPreferredLanguage()
            );
        }

        return userPreferenceRepository.save(prefToSave);
    }

    // Delete user preferences
    public void deletePreferences(Long userId) {
        Optional<UserPreference> preference =
                userPreferenceRepository.findByUserId(userId);

        if (preference.isPresent()) {
            userPreferenceRepository.delete(preference.get());
        }
    }
}
