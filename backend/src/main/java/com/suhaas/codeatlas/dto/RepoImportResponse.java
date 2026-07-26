package com.suhaas.codeatlas.dto;

public class RepoImportResponse {

    private String repoId;
    private String githubUrl;
    private String status;
    private int totalFiles;
    private int javaFileCount;
    private FileNode fileTree;

    public RepoImportResponse() {
    }

    public RepoImportResponse(String repoId, String githubUrl, String status,
                               int totalFiles, int javaFileCount, FileNode fileTree) {
        this.repoId = repoId;
        this.githubUrl = githubUrl;
        this.status = status;
        this.totalFiles = totalFiles;
        this.javaFileCount = javaFileCount;
        this.fileTree = fileTree;
    }

    public String getRepoId() {
        return repoId;
    }

    public void setRepoId(String repoId) {
        this.repoId = repoId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(int totalFiles) {
        this.totalFiles = totalFiles;
    }

    public int getJavaFileCount() {
        return javaFileCount;
    }

    public void setJavaFileCount(int javaFileCount) {
        this.javaFileCount = javaFileCount;
    }

    public FileNode getFileTree() {
        return fileTree;
    }

    public void setFileTree(FileNode fileTree) {
        this.fileTree = fileTree;
    }
}
