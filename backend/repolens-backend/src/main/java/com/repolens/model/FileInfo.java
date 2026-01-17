package com.repolens.model;

// Represents metadata for a file in the repository
public record FileInfo(String relativePath, String extension, long sizeInBytes) {
}
