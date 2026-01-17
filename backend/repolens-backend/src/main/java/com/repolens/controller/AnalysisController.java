package com.repolens.controller;

import com.repolens.analysis.AnalysisPipeline;
import com.repolens.config.AppConfig;
import com.repolens.model.AnalysisResult;
import com.repolens.model.AnalyzeRequest;
import com.repolens.service.ExplanationService;
import com.repolens.service.RepoAnalysisCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

// Handles HTTP requests for analysis
@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final AnalysisPipeline analysisPipeline;
    private final RepoAnalysisCache cache;
    private final AppConfig appConfig;
    private final ExplanationService explanationService;

    public AnalysisController(AnalysisPipeline analysisPipeline, RepoAnalysisCache cache,
                            AppConfig appConfig, ExplanationService explanationService) {
        this.analysisPipeline = analysisPipeline;
        this.cache = cache;
        this.appConfig = appConfig;
        this.explanationService = explanationService;
    }

    // Analyzes a repository and returns the analysis results
    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResult> analyze(@RequestBody AnalyzeRequest request) {
        try {
            String repoPath;

            if (request.repoUrl() != null && !request.repoUrl().isEmpty()) {
                // Check cache first
                if (cache.contains(request.repoUrl())) {
                    return ResponseEntity.ok(cache.get(request.repoUrl()));
                }

                // Clone repository to temporary directory
                repoPath = cloneRepository(request.repoUrl());
                try {
                    // Analyze the cloned repository
                    AnalysisResult result = analysisPipeline.analyzeRepository(repoPath);

                    // Generate AI explanations if enabled
                    if (appConfig.isAiExplanationsEnabled()) {
                        explanationService.generateExplanations(result.getRepoInsight());
                    }

                    // Cache the result
                    cache.put(request.repoUrl(), result);
                    return ResponseEntity.ok(result);
                } finally {
                    // Clean up temporary directory
                    cleanupTempDirectory(repoPath);
                }
            } else {
                // Use placeholder local repository path
                repoPath = "c:\\Users\\saima\\Documents\\Sai-projects\\git-Repolens";
                AnalysisResult result = analysisPipeline.analyzeRepository(repoPath);
                return ResponseEntity.ok(result);
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String cloneRepository(String repoUrl) throws IOException, InterruptedException {
        // Create temporary directory
        Path tempDir = Files.createTempDirectory("repolens-clone");

        // Clone repository using git
        ProcessBuilder pb = new ProcessBuilder("git", "clone", "--depth", "1", repoUrl, tempDir.toString());
        pb.inheritIO();
        Process process = pb.start();
        boolean finished = process.waitFor(60, TimeUnit.SECONDS); // 60 second timeout

        if (!finished || process.exitValue() != 0) {
            cleanupTempDirectory(tempDir.toString());
            throw new IOException("Failed to clone repository");
        }

        return tempDir.toString();
    }

    private void cleanupTempDirectory(String path) {
        try {
            Path tempPath = Path.of(path);
            if (Files.exists(tempPath)) {
                // Recursively delete directory (simplified - in production, use proper deletion)
                Files.walk(tempPath)
                    .map(Path::toFile)
                    .forEach(file -> {
                        if (!file.delete()) {
                            file.deleteOnExit(); // Fallback
                        }
                    });
                Files.deleteIfExists(tempPath);
            }
        } catch (IOException e) {
            // Log error but don't fail
            System.err.println("Failed to cleanup temp directory: " + path);
        }
    }
}
