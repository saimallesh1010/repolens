package com.repolens.analysis;

import com.repolens.model.ClassInfo;
import com.repolens.model.RepoGraph;
import com.repolens.model.RepoInsight;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

// Performs rule-based inference of architecture and tech stack
@Service
public class ArchitectureInference {

    // Infers architecture type and tech stack based on detected classes and files
    public RepoInsight infer(RepoGraph repoGraph) {
        RepoInsight insight = new RepoInsight();

        inferArchitecture(insight, repoGraph);
        inferTechStack(insight, repoGraph);

        return insight;
    }

    private void inferArchitecture(RepoInsight insight, RepoGraph repoGraph) {
        Set<String> roles = new HashSet<>();
        boolean hasController = false;
        boolean hasService = false;
        boolean hasRepository = false;
        boolean hasEntrypoint = false;
        int controllerCount = 0;
        int serviceCount = 0;
        int repositoryCount = 0;

        // Analyze class roles and counts
        for (ClassInfo classInfo : repoGraph.getClasses()) {
            String role = classInfo.role();
            roles.add(role);
            switch (role) {
                case "controller":
                    hasController = true;
                    controllerCount++;
                    break;
                case "service":
                    hasService = true;
                    serviceCount++;
                    break;
                case "repository":
                    hasRepository = true;
                    repositoryCount++;
                    break;
                case "entrypoint":
                    hasEntrypoint = true;
                    break;
            }
        }

        // Detect package-based modular structure
        Set<String> topLevelPackages = detectTopLevelPackages(repoGraph);
        boolean hasModularStructure = hasPackageBasedModules(topLevelPackages);

        // Strong layered architecture: all layers present with multiple instances and modular structure
        if (hasController && hasService && hasRepository &&
            controllerCount > 1 && serviceCount > 1 && repositoryCount > 1 && hasModularStructure) {
            insight.setArchitectureType("Strong Layered Architecture");
        }
        // Standard layered architecture: all layers present
        else if (hasController && hasService && hasRepository) {
            insight.setArchitectureType("Layered Architecture");
        }
        // Spring MVC if controllers exist (and entry point for Spring Boot)
        else if (hasController && hasEntrypoint) {
            insight.setArchitectureType("Spring Boot MVC");
        }
        else if (hasController) {
            insight.setArchitectureType("Spring MVC");
        }
        else {
            insight.setArchitectureType("Unknown");
        }
    }

    private Set<String> detectTopLevelPackages(RepoGraph repoGraph) {
        Set<String> packages = new HashSet<>();
        for (ClassInfo classInfo : repoGraph.getClasses()) {
            String packageName = classInfo.packageName();
            if (!packageName.isEmpty()) {
                // Get top-level package (first segment)
                String[] parts = packageName.split("\\.");
                if (parts.length > 1) {
                    packages.add(parts[1]); // Skip domain part like com
                }
            }
        }
        return packages;
    }

    private boolean hasPackageBasedModules(Set<String> topLevelPackages) {
        // Check for common modular package names
        Set<String> modularIndicators = Set.of("controller", "service", "repository", "model", "config", "util");
        return topLevelPackages.stream().anyMatch(modularIndicators::contains);
    }

    private void inferTechStack(RepoInsight insight, RepoGraph repoGraph) {
        Set<String> techStack = new HashSet<>();

        // Always assume Spring Boot for this project structure
        techStack.add("Spring Boot");

        // Check for Spring MVC based on controllers
        boolean hasController = repoGraph.getClasses().stream()
            .anyMatch(ci -> "controller".equals(ci.role()));
        if (hasController) {
            techStack.add("Spring MVC");
        }

        // Check for JPA/Hibernate based on repository role
        boolean hasRepository = repoGraph.getClasses().stream()
            .anyMatch(ci -> "repository".equals(ci.role()));
        if (hasRepository) {
            techStack.add("JPA / Hibernate");
        }

        // Check for entities
        boolean hasEntity = repoGraph.getClasses().stream()
            .anyMatch(ci -> "entity".equals(ci.role()));
        if (hasEntity) {
            techStack.add("JPA / Hibernate");
        }

        // Check for configuration
        boolean hasConfiguration = repoGraph.getClasses().stream()
            .anyMatch(ci -> "configuration".equals(ci.role()));
        if (hasConfiguration) {
            techStack.add("Spring Boot");
        }

        // Note: MongoDB and JUnit detection would require parsing imports,
        // which is not implemented in this basic version

        insight.setDetectedTechStack(techStack.stream().sorted().toList());
    }
}
