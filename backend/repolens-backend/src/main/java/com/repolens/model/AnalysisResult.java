package com.repolens.model;

// Contains the results of repository analysis including graph and insights
public class AnalysisResult {

    private RepoGraph repoGraph;
    private RepoInsight repoInsight;

    public AnalysisResult() {
    }

    public AnalysisResult(RepoGraph repoGraph, RepoInsight repoInsight) {
        this.repoGraph = repoGraph;
        this.repoInsight = repoInsight;
    }

    public RepoGraph getRepoGraph() {
        return repoGraph;
    }

    public void setRepoGraph(RepoGraph repoGraph) {
        this.repoGraph = repoGraph;
    }

    public RepoInsight getRepoInsight() {
        return repoInsight;
    }

    public void setRepoInsight(RepoInsight repoInsight) {
        this.repoInsight = repoInsight;
    }
}
