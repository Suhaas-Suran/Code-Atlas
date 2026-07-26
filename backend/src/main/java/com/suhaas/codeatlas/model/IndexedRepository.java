package com.suhaas.codeatlas.model;

import com.suhaas.codeatlas.dto.FileNode;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/**
 * Holds everything we know about one imported repository.
 * v1 keeps this in memory (see RepoRegistry) - a real persistence layer
 * (e.g. a DB or Neo4j) is a later-version concern, not a v1 one.
 */
public class IndexedRepository {

    public enum Status {
        CLONING,
        INDEXING,
        PARSING,
        READY,
        FAILED
    }

    private final String repoId;
    private final String githubUrl;
    private final Path localPath;
    private final Instant importedAt;

    private volatile Status status;
    private volatile String errorMessage;
    private volatile FileNode fileTree;
    private volatile int totalFiles;
    private volatile int javaFileCount;
    private volatile List<ParsedClass> parsedClasses = List.of();
    private volatile List<ParseFailure> parseFailures = List.of();

    public IndexedRepository(String repoId, String githubUrl, Path localPath) {
        this.repoId = repoId;
        this.githubUrl = githubUrl;
        this.localPath = localPath;
        this.importedAt = Instant.now();
        this.status = Status.CLONING;
    }

    public String getRepoId() {
        return repoId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public Path getLocalPath() {
        return localPath;
    }

    public Instant getImportedAt() {
        return importedAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public FileNode getFileTree() {
        return fileTree;
    }

    public void setFileTree(FileNode fileTree) {
        this.fileTree = fileTree;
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

    public List<ParsedClass> getParsedClasses() { return parsedClasses; }
    public void setParsedClasses(List<ParsedClass> parsedClasses) { this.parsedClasses = parsedClasses; }
    public List<ParseFailure> getParseFailures() { return parseFailures; }
    public void setParseFailures(List<ParseFailure> parseFailures) { this.parseFailures = parseFailures; }
}
