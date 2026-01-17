package com.repolens.analysis;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.repolens.model.ClassInfo;
import com.repolens.model.FileInfo;
import com.repolens.model.RepoGraph;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.Set;

// Analyzes Java code structure using AST parsing
@Service
public class CodeStructureAnalyzer {

    private final JavaParser javaParser = new JavaParser();

    // Analyzes Java files in the repository to detect class roles
    public void analyzeCodeStructure(RepoGraph repoGraph, String rootPath) {
        for (FileInfo fileInfo : repoGraph.getFiles()) {
            if ("java".equals(fileInfo.extension())) {
                parseJavaFile(repoGraph, rootPath, fileInfo);
            }
        }
    }

    private void parseJavaFile(RepoGraph repoGraph, String rootPath, FileInfo fileInfo) {
        File file = new File(rootPath, fileInfo.relativePath());
        try {
            ParseResult<CompilationUnit> parseResult = javaParser.parse(file);
            if (parseResult.isSuccessful()) {
                CompilationUnit cu = parseResult.getResult().orElse(null);
                if (cu != null) {
                    String packageName = cu.getPackageDeclaration()
                        .map(pd -> pd.getName().asString())
                        .orElse("");

                    for (ClassOrInterfaceDeclaration classDecl : cu.findAll(ClassOrInterfaceDeclaration.class)) {
                        String className = classDecl.getNameAsString();
                        String role = detectRole(classDecl);
                        if (!role.isEmpty()) {
                            repoGraph.getClasses().add(new ClassInfo(className, packageName, role));
                        }
                    }
                }
            }
        } catch (IOException e) {
            // Skip files that cannot be parsed
        }
    }

    private String detectRole(ClassOrInterfaceDeclaration classDecl) {
        // Check annotations first
        for (AnnotationExpr ann : classDecl.getAnnotations()) {
            String annName = ann.getNameAsString();
            switch (annName) {
                case "SpringBootApplication":
                    return "entrypoint"; // Application entry point
                case "RestController":
                case "Controller":
                    return "controller";
                case "Service":
                    return "service";
                case "Repository":
                    return "repository";
                case "Entity":
                    return "entity";
                case "Configuration":
                    return "configuration";
            }
        }

        // Check for main method (alternative entry point detection)
        if (hasMainMethod(classDecl)) {
            return "entrypoint";
        }

        // Check implemented interfaces for repositories
        for (ClassOrInterfaceType type : classDecl.getImplementedTypes()) {
            if ("JpaRepository".equals(type.getNameAsString())) {
                return "repository";
            }
        }

        return "";
    }

    private boolean hasMainMethod(ClassOrInterfaceDeclaration classDecl) {
        return classDecl.getMethods().stream()
            .anyMatch(method -> "main".equals(method.getNameAsString()) &&
                               method.isStatic() &&
                               method.getParameters().size() == 1);
    }
}
