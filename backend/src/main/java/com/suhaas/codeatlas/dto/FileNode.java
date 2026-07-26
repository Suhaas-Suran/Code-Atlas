package com.suhaas.codeatlas.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * A single node in the repository's file tree.
 * type is either "FILE" or "DIRECTORY".
 * children is only populated for directories.
 */
public class FileNode {

    private String name;
    private String path;
    private String type;
    private boolean javaFile;
    private List<FileNode> children = new ArrayList<>();

    public FileNode() {
    }

    public FileNode(String name, String path, String type, boolean javaFile) {
        this.name = name;
        this.path = path;
        this.type = type;
        this.javaFile = javaFile;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isJavaFile() {
        return javaFile;
    }

    public void setJavaFile(boolean javaFile) {
        this.javaFile = javaFile;
    }

    public List<FileNode> getChildren() {
        return children;
    }

    public void setChildren(List<FileNode> children) {
        this.children = children;
    }
}
