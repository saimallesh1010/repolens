package com.repolens.analysis;

import com.repolens.config.AppConfig;
import com.repolens.contribution.ContributionAnalyzer;
import com.repolens.contribution.PRGuidanceGenerator;
import com.repolens.model.AnalysisResult;
import com.repolens.model.RepoGraph;
import com.repolens.model.RepoInsight;
import com.repolens.scanner.RepoScanner;
import org.springframework.stereotype.Service;

// Orchestrates the analysis process
@Service
public class AnalysisPipeline {

    private final AppConfig appConfig;
    private final RepoScanner repoScanner;
    private final CodeStructureAnalyzer codeStructureAnalyzer;
    private final ArchitectureInference architectureInference;
    private final ContributionAnalyzer contributionAnalyzer;
    private final PRGuidanceGenerator prGuidanceGenerator;

    public AnalysisPipeline(AppConfig appConfig, RepoScanner repoScanner, CodeStructureAnalyzer codeStructureAnalyzer, ArchitectureInference architectureInference, ContributionAnalyzer contributionAnalyzer, PRGuidanceGenerator prGuidanceGenerator) {
        this.appConfig = appConfig;
        this.repoScanner = repoScanner;
        this.codeStructureAnalyzer = codeStructureAnalyzer;
        this.architectureInference = architectureInference;
        this.contributionAnalyzer = contributionAnalyzer;
        this.prGuidanceGenerator = prGuidanceGenerator;
    }

    // Initiates repository scanning, code structure analysis, architecture inference, contribution analysis, and PR guidance generation
    public AnalysisResult analyzeRepository(String rootPath) {
        RepoGraph repoGraph = repoScanner.scanRepository(rootPath);
        codeStructureAnalyzer.analyzeCodeStructure(repoGraph, rootPath);
        RepoInsight repoInsight = architectureInference.infer(repoGraph);
        contributionAnalyzer.analyzeContributions(repoGraph, repoInsight, rootPath);
        prGuidanceGenerator.generatePRGuidance(repoInsight.getContributionHints(), repoInsight.getPrSuggestions());
        return new AnalysisResult(repoGraph, repoInsight);
    }
}
