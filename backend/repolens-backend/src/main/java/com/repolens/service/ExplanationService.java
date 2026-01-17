package com.repolens.service;

import com.repolens.model.ContributionHint;
import com.repolens.model.PRSuggestion;
import com.repolens.model.RepoInsight;
import org.springframework.stereotype.Service;

// Service for generating human-readable explanations of repository insights
// Uses template-based generation to explain existing analysis data
@Service
public class ExplanationService {

    // Generates explanations for all aspects of the repository insight
    public void generateExplanations(RepoInsight insight) {
        explainArchitecture(insight);
        explainTechStack(insight);
        explainContributions(insight);
        explainPRGuidance(insight);
    }

    private void explainArchitecture(RepoInsight insight) {
        String architecture = insight.getArchitectureType();
        if (architecture != null && !architecture.equals("Unknown")) {
            String explanation = String.format(
                "This project follows a %s architecture. This means the codebase is organized " +
                "with clear separation of concerns, making it easier to maintain and scale. " +
                "The layered approach helps developers understand the system flow and locate " +
                "relevant code more efficiently.",
                architecture.toLowerCase()
            );
            insight.getExplanations().put("architecture", explanation);
        }
    }

    private void explainTechStack(RepoInsight insight) {
        if (insight.getDetectedTechStack() != null && !insight.getDetectedTechStack().isEmpty()) {
            String techList = String.join(", ", insight.getDetectedTechStack());
            String explanation = String.format(
                "The project utilizes a modern tech stack including %s. This combination " +
                "provides robust development capabilities with Spring Boot offering rapid " +
                "application setup, JPA/Hibernate handling data persistence, and MVC patterns " +
                "ensuring clean web layer separation.",
                techList
            );
            insight.getExplanations().put("techStack", explanation);
        }
    }

    private void explainContributions(RepoInsight insight) {
        if (insight.getContributionHints() != null && !insight.getContributionHints().isEmpty()) {
            int count = insight.getContributionHints().size();
            long beginnerCount = insight.getContributionHints().stream()
                .mapToLong(h -> "BEGINNER".equals(h.estimatedDifficulty().toString()) ? 1 : 0)
                .sum();

            String explanation = String.format(
                "Found %d contribution opportunities in this repository. %d of these are " +
                "marked as beginner-friendly, making this a welcoming project for new contributors. " +
                "These opportunities include code cleanup, documentation improvements, and feature " +
                "enhancements that can help both contributors learn and the project improve.",
                count, beginnerCount
            );
            insight.getExplanations().put("contributions", explanation);
        }
    }

    private void explainPRGuidance(RepoInsight insight) {
        if (insight.getPrSuggestions() != null && !insight.getPrSuggestions().isEmpty()) {
            PRSuggestion firstSuggestion = insight.getPrSuggestions().get(0);
            String explanation = String.format(
                "The recommended first contribution is '%s', classified as %s difficulty. " +
                "Starting with this PR will provide the most immediate value to the project while " +
                "matching your skill level. Focus on understanding the existing codebase patterns " +
                "before implementing changes, and don't hesitate to ask for guidance from maintainers.",
                firstSuggestion.title(),
                firstSuggestion.difficultyLevel().toString().toLowerCase()
            );
            insight.getExplanations().put("prGuidance", explanation);
        }
    }
}
