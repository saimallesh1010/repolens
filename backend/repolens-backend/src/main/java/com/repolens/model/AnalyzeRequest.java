package com.repolens.model;

// Request model for repository analysis
public record AnalyzeRequest(String owner, String repo, String repoUrl) {
}
