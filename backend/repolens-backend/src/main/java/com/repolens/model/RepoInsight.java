package com.repolens.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Provides insights into repository data including architecture, tech stack, contribution opportunities, PR suggestions, and AI explanations
public class RepoInsight {

    private String architectureType;
    private List<String> detectedTechStack;
    private List<ContributionHint> contributionHints;
    private List<PRSuggestion> prSuggestions;
    private Map<String, String> explanations;

    public RepoInsight() {
        this.detectedTechStack = new ArrayList<>();
        this.contributionHints = new ArrayList<>();
        this.prSuggestions = new ArrayList<>();
        this.explanations = new HashMap<>();
    }

    public String getArchitectureType() {
        return architectureType;
    }

    public void setArchitectureType(String architectureType) {
        this.architectureType = architectureType;
    }

    public List<String> getDetectedTechStack() {
        return detectedTechStack;
    }

    public void setDetectedTechStack(List<String> detectedTechStack) {
        this.detectedTechStack = detectedTechStack;
    }

    public List<ContributionHint> getContributionHints() {
        return contributionHints;
    }

    public void setContributionHints(List<ContributionHint> contributionHints) {
        this.contributionHints = contributionHints;
    }

    public List<PRSuggestion> getPrSuggestions() {
        return prSuggestions;
    }

    public void setPrSuggestions(List<PRSuggestion> prSuggestions) {
        this.prSuggestions = prSuggestions;
    }

    public Map<String, String> getExplanations() {
        return explanations;
    }

    public void setExplanations(Map<String, String> explanations) {
        this.explanations = explanations;
    }
}
