package com.repolens.service;

import com.repolens.model.AnalysisResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

// Simple in-memory cache for repository analysis results
@Service
public class RepoAnalysisCache {

    private final ConcurrentHashMap<String, AnalysisResult> cache = new ConcurrentHashMap<>();

    // Retrieves cached analysis result for a repository URL
    public AnalysisResult get(String repoUrl) {
        return cache.get(repoUrl);
    }

    // Stores analysis result for a repository URL
    public void put(String repoUrl, AnalysisResult result) {
        cache.put(repoUrl, result);
    }

    // Checks if a repository URL has cached results
    public boolean contains(String repoUrl) {
        return cache.containsKey(repoUrl);
    }

    // Clears all cached results (for maintenance)
    public void clear() {
        cache.clear();
    }
}
