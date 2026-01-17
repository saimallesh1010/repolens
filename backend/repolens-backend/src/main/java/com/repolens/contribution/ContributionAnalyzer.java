package com.repolens.contribution;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.comments.Comment;
import com.repolens.model.ClassInfo;
import com.repolens.model.ContributionHint;
import com.repolens.model.Difficulty;
import com.repolens.model.FileInfo;
import com.repolens.model.RepoGraph;
import com.repolens.model.RepoInsight;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Analyzes contribution opportunities in the repository
@Service
public class ContributionAnalyzer {

    private final JavaParser javaParser = new JavaParser();
    private static final int LARGE_CLASS_LINE_THRESHOLD = 300;

    // Analyzes the repository for contribution opportunities and populates RepoInsight
    public void analyzeContributions(RepoGraph repoGraph, RepoInsight repoInsight, String rootPath) {
        detectTodoComments(repoGraph, repoInsight, rootPath);
        detectLargeClasses(repoGraph, repoInsight, rootPath);
        detectMissingTests(repoGraph, repoInsight);
        detectMissingDocumentation(repoGraph, repoInsight);
    }

    private void detectTodoComments(RepoGraph repoGraph, RepoInsight repoInsight, String rootPath) {
        for (FileInfo fileInfo : repoGraph.getFiles()) {
            if ("java".equals(fileInfo.extension())) {
                parseForTodoComments(repoInsight, rootPath, fileInfo);
            }
        }
    }

    private void parseForTodoComments(RepoInsight repoInsight, String rootPath, FileInfo fileInfo) {
        File file = new File(rootPath, fileInfo.relativePath());
        try {
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            if (parseResult.isSuccessful()) {
                CompilationUnit cu = parseResult.getResult().orElse(null);
                if (cu != null) {
                    List<Comment> comments = cu.getAllComments();
                    for (Comment comment : comments) {
                        String content = comment.getContent().toUpperCase();
                        if (content.contains("TODO") || content.contains("FIXME")) {
                            repoInsight.getContributionHints().add(new ContributionHint(
                                "TODO_COMMENT",
                                "Found TODO or FIXME comment that could be addressed",
                                fileInfo.relativePath(),
                                Difficulty.INTERMEDIATE
                            ));
                            break; // Only one hint per file
                        }
                    }
                }
            }
        } catch (IOException e) {
            // Skip files that cannot be parsed
        }
    }

    private void detectLargeClasses(RepoGraph repoGraph, RepoInsight repoInsight, String rootPath) {
        for (FileInfo fileInfo : repoGraph.getFiles()) {
            if ("java".equals(fileInfo.extension())) {
                parseForLargeClasses(repoInsight, rootPath, fileInfo);
            }
        }
    }

    private void parseForLargeClasses(RepoInsight repoInsight, String rootPath, FileInfo fileInfo) {
        File file = new File(rootPath, fileInfo.relativePath());
        try {
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            if (parseResult.isSuccessful()) {
                CompilationUnit cu = parseResult.getResult().orElse(null);
                if (cu != null) {
                    for (ClassOrInterfaceDeclaration classDecl : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                        int lineCount = classDecl.getRange()
                            .map(range -> range.end.line - range.begin.line + 1)
                            .orElse(0);
                        int methodCount = classDecl.getMethods().size();

                        // Consider both line count and method count for large class detection
                        boolean isLargeByLines = lineCount > LARGE_CLASS_LINE_THRESHOLD;
                        boolean isLargeByMethods = methodCount > 15; // High method count threshold

                        if (isLargeByLines || isLargeByMethods) {
                            String reason = isLargeByLines ?
                                "Class exceeds " + LARGE_CLASS_LINE_THRESHOLD + " lines" :
                                "Class has " + methodCount + " methods";
                            repoInsight.getContributionHints().add(new ContributionHint(
                                "LARGE_CLASS",
                                reason + " and could be refactored",
                                fileInfo.relativePath(),
                                Difficulty.ADVANCED
                            ));
                        }
                    }
                }
            }
        } catch (IOException e) {
            // Skip files that cannot be parsed
        }
    }

    private void detectMissingTests(RepoGraph repoGraph, RepoInsight repoInsight) {
        // Collect all unique packages that contain classes
        Set<String> packagesWithClasses = repoGraph.getClasses().stream()
            .map(ClassInfo::packageName)
            .filter(pkg -> !pkg.isEmpty())
            .collect(Collectors.toSet());

        // Check for missing test directories per package
        Set<String> packagesWithTests = repoGraph.getFiles().stream()
            .filter(file -> file.relativePath().startsWith("src/test/java/"))
            .map(file -> {
                // Extract package from test file path
                String path = file.relativePath();
                String packagePath = path.replace("src/test/java/", "").replace(".java", "");
                return packagePath.replace("/", ".");
            })
            .collect(Collectors.toSet());

        // Identify packages missing tests
        List<String> packagesMissingTests = packagesWithClasses.stream()
            .filter(pkg -> !packagesWithTests.contains(pkg))
            .sorted()
            .toList();

        if (!packagesMissingTests.isEmpty()) {
            String description = "Missing unit tests for packages: " + String.join(", ", packagesMissingTests);
            repoInsight.getContributionHints().add(new ContributionHint(
                "MISSING_TESTS",
                description + " - consider adding unit tests",
                null,
                Difficulty.INTERMEDIATE
            ));
        }
    }

    private void detectMissingDocumentation(RepoGraph repoGraph, RepoInsight repoInsight) {
        Set<String> fileNames = repoGraph.getFiles().stream()
            .map(file -> Paths.get(file.relativePath()).getFileName().toString().toLowerCase())
            .collect(Collectors.toSet());

        boolean hasReadme = fileNames.stream().anyMatch(name -> name.startsWith("readme"));
        boolean hasContributing = fileNames.stream().anyMatch(name -> name.startsWith("contributing"));

        if (!hasReadme) {
            repoInsight.getContributionHints().add(new ContributionHint(
                "MISSING_DOCUMENTATION",
                "README file not found - consider adding project documentation",
                null,
                Difficulty.BEGINNER
            ));
        }

        if (!hasContributing) {
            repoInsight.getContributionHints().add(new ContributionHint(
                "MISSING_DOCUMENTATION",
                "CONTRIBUTING file not found - consider adding contribution guidelines",
                null,
                Difficulty.BEGINNER
            ));
        }
    }
}
