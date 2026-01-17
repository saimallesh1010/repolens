package com.repolens.service;

import com.repolens.analysis.AnalysisPipeline;
import com.repolens.contribution.ContributionAnalyzer;
import com.repolens.scanner.RepoScanner;
import org.springframework.stereotype.Service;

// Main service for repository analysis operations
@Service
public class RepoAnalysisService {

    private final RepoScanner repoScanner;
    private final AnalysisPipeline analysisPipeline;
    private final ContributionAnalyzer contributionAnalyzer;

    public RepoAnalysisService(RepoScanner repoScanner, AnalysisPipeline analysisPipeline, ContributionAnalyzer contributionAnalyzer) {
        this.repoScanner = repoScanner;
        this.analysisPipeline = analysisPipeline;
        this.contributionAnalyzer = contributionAnalyzer;
    }

}
