package com.repolens.contribution;

import com.repolens.model.ContributionHint;
import com.repolens.model.Difficulty;
import com.repolens.model.PRSuggestion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Generates pull request guidance by grouping contribution hints into actionable suggestions
@Service
public class PRGuidanceGenerator {

    // Groups contribution hints into PR suggestions based on categories
    public void generatePRGuidance(List<ContributionHint> contributionHints, List<PRSuggestion> prSuggestions) {
        generateDocumentationPR(contributionHints, prSuggestions);
        generateTestPR(contributionHints, prSuggestions);
        generateRefactoringPR(contributionHints, prSuggestions);
    }

    private void generateDocumentationPR(List<ContributionHint> contributionHints, List<PRSuggestion> prSuggestions) {
        List<ContributionHint> docHints = contributionHints.stream()
            .filter(hint -> "MISSING_DOCUMENTATION".equals(hint.type()))
            .toList();

        if (!docHints.isEmpty()) {
            prSuggestions.add(new PRSuggestion(
                "Improve Documentation",
                "Add missing README and CONTRIBUTING files to help users understand the project and guide contributors",
                new ArrayList<>(), // No specific affected files
                Difficulty.BEGINNER
            ));
        }
    }

    private void generateTestPR(List<ContributionHint> contributionHints, List<PRSuggestion> prSuggestions) {
        List<ContributionHint> testHints = contributionHints.stream()
            .filter(hint -> "MISSING_TESTS".equals(hint.type()))
            .toList();

        if (!testHints.isEmpty()) {
            prSuggestions.add(new PRSuggestion(
                "Add Unit Tests",
                "Set up a test directory structure and add basic unit tests to improve code reliability and maintainability",
                new ArrayList<>(), // No specific affected files
                Difficulty.INTERMEDIATE
            ));
        }
    }

    private void generateRefactoringPR(List<ContributionHint> contributionHints, List<PRSuggestion> prSuggestions) {
        List<ContributionHint> refactorHints = contributionHints.stream()
            .filter(hint -> "TODO_COMMENT".equals(hint.type()) || "LARGE_CLASS".equals(hint.type()))
            .toList();

        if (!refactorHints.isEmpty()) {
            List<String> affectedFiles = refactorHints.stream()
                .map(ContributionHint::affectedFile)
                .filter(file -> file != null)
                .distinct()
                .collect(Collectors.toList());

            prSuggestions.add(new PRSuggestion(
                "Code Cleanup and Refactoring",
                "Address TODO/FIXME comments and refactor large classes to improve code maintainability and readability",
                affectedFiles,
                Difficulty.ADVANCED
            ));
        }
    }
}
