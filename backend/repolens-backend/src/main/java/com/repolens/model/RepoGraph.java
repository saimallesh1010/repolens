package com.repolens.model;

import java.util.ArrayList;
import java.util.List;

// Represents the graph structure of a repository, containing file and class metadata
public class RepoGraph {

    private List<FileInfo> files;
    private List<ClassInfo> classes;

    public RepoGraph() {
        this.files = new ArrayList<>();
        this.classes = new ArrayList<>();
    }

    public List<FileInfo> getFiles() {
        return files;
    }

    public void setFiles(List<FileInfo> files) {
        this.files = files;
    }

    public List<ClassInfo> getClasses() {
        return classes;
    }

    public void setClasses(List<ClassInfo> classes) {
        this.classes = classes;
    }
}
