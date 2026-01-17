package com.repolens.model;

import java.util.List;

// Represents a pull request suggestion for contribution opportunities
public record PRSuggestion(String title, String summary, List<String> affectedFiles, Difficulty difficultyLevel) {
}
