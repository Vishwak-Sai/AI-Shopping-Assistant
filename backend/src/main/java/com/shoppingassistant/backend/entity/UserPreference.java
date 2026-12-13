package com.shoppingassistant.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "user_preferences")
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(columnDefinition = "TEXT")
    private String preferredCategories;

    @Column(columnDefinition = "TEXT")
    private String preferredColors;

    @Column(columnDefinition = "TEXT")
    private String preferredBrands;

    @Column(columnDefinition = "TEXT")
    private String preferredSizes;

    @Column(columnDefinition = "TEXT")
    private String preferredStyle;

    @Column(columnDefinition = "TEXT")
    private String preferredOccasions;

    @Column(precision = 10, scale = 2)
    private BigDecimal minimumBudget;

    @Column(precision = 10, scale = 2)
    private BigDecimal maximumBudget;

    private String preferredLanguage;

    public UserPreference() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public String getPreferredCategories() {
        return preferredCategories;
    }

    public void setPreferredCategories(String preferredCategories) {
        this.preferredCategories = preferredCategories;
    }

    public String getPreferredColors() {
        return preferredColors;
    }

    public void setPreferredColors(String preferredColors) {
        this.preferredColors = preferredColors;
    }

    public String getPreferredBrands() {
        return preferredBrands;
    }

    public void setPreferredBrands(String preferredBrands) {
        this.preferredBrands = preferredBrands;
    }

    public String getPreferredSizes() {
        return preferredSizes;
    }

    public void setPreferredSizes(String preferredSizes) {
        this.preferredSizes = preferredSizes;
    }

    public String getPreferredStyle() {
        return preferredStyle;
    }

    public void setPreferredStyle(String preferredStyle) {
        this.preferredStyle = preferredStyle;
    }

    public String getPreferredOccasions() {
        return preferredOccasions;
    }

    public void setPreferredOccasions(String preferredOccasions) {
        this.preferredOccasions = preferredOccasions;
    }

    public BigDecimal getMinimumBudget() {
        return minimumBudget;
    }

    public void setMinimumBudget(BigDecimal minimumBudget) {
        this.minimumBudget = minimumBudget;
    }

    public BigDecimal getMaximumBudget() {
        return maximumBudget;
    }

    public void setMaximumBudget(BigDecimal maximumBudget) {
        this.maximumBudget = maximumBudget;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}
