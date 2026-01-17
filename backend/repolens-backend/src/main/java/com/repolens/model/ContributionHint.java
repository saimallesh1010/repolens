package com.repolens.model;

// Represents a contribution opportunity hint
public record ContributionHint(String type, String description, String affectedFile, Difficulty estimatedDifficulty) {
}
