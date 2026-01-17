package com.repolens.scanner;

import com.repolens.model.FileInfo;
import com.repolens.model.RepoGraph;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

// Scans repository structure and files, collecting metadata
@Service
public class RepoScanner {

    // Performs recursive directory scanning starting from the root path
    // Ignores common non-source directories and collects file metadata
    public RepoGraph scanRepository(String rootPath) {
        RepoGraph repoGraph = new RepoGraph();
        Path root = Paths.get(rootPath);
        Set<String> ignoredDirs = Set.of(".git", "node_modules", "target", "build", "dist", "out");

        try {
            Files.walk(root)
                .filter(Files::isRegularFile)
                .filter(path -> {
                    // Check if any ancestor directory should be ignored
                    Path relative = root.relativize(path);
                    for (int i = 0; i < relative.getNameCount(); i++) {
                        if (ignoredDirs.contains(relative.getName(i).toString())) {
                            return false;
                        }
                    }
                    return true;
                })
                .forEach(path -> {
                    Path relative = root.relativize(path);
                    String relPath = relative.toString().replace("\\", "/"); // Normalize path separators
                    String fileName = relative.getFileName().toString();
                    String extension = "";
                    int dotIndex = fileName.lastIndexOf('.');
                    if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                        extension = fileName.substring(dotIndex + 1);
                    }
                    long sizeInBytes = 0;
                    try {
                        sizeInBytes = Files.size(path);
                    } catch (IOException e) {
                        // Skip files that can't be accessed
                    }
                    repoGraph.getFiles().add(new FileInfo(relPath, extension, sizeInBytes));
                });
        } catch (IOException e) {
            // Handle scanning errors gracefully
        }

        return repoGraph;
    }
}
