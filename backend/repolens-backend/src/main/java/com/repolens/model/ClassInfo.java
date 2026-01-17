package com.repolens.model;

// Represents metadata for a Java class with its detected role
public record ClassInfo(String className, String packageName, String role) {
}
