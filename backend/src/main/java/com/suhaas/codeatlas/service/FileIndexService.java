package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.dto.FileNode;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class FileIndexService {

    // Directories we never want cluttering the tree or slowing down indexing
    private static final Set<String> IGNORED_DIRS = Set.of(
            ".git", "target", "build", "node_modules", ".idea", ".mvn", "out", "dist"
    );

    public static class IndexResult {
        public final FileNode tree;
        public final int totalFiles;
        public final int javaFileCount;
        public final List<String> javaFilePaths; // relative paths, forward-slash normalized

        public IndexResult(FileNode tree, int totalFiles, int javaFileCount, List<String> javaFilePaths) {
            this.tree = tree;
            this.totalFiles = totalFiles;
            this.javaFileCount = javaFileCount;
            this.javaFilePaths = javaFilePaths;
        }
    }

    public IndexResult buildFileTree(Path repoRoot) {
        AtomicInteger totalFiles = new AtomicInteger(0);
        AtomicInteger javaFiles = new AtomicInteger(0);
        List<String> javaFilePaths = new ArrayList<>();

        FileNode root = walk(repoRoot.toFile(), repoRoot, totalFiles, javaFiles, javaFilePaths);
        return new IndexResult(root, totalFiles.get(), javaFiles.get(), javaFilePaths);
    }

    private FileNode walk(File current, Path repoRoot, AtomicInteger totalFiles,
                          AtomicInteger javaFiles, List<String> javaFilePaths) {
        String relativePath = repoRoot.relativize(current.toPath()).toString().replace('\\', '/');
        boolean isJava = current.isFile() && current.getName().endsWith(".java");

        FileNode node = new FileNode(
                current.getName().isEmpty() ? repoRoot.getFileName().toString() : current.getName(),
                relativePath,
                current.isDirectory() ? "DIRECTORY" : "FILE",
                isJava
        );

        if (current.isFile()) {
            totalFiles.incrementAndGet();
            if (isJava) {
                javaFiles.incrementAndGet();
                javaFilePaths.add(relativePath);
            }
            return node;
        }

        File[] children = current.listFiles();
        if (children == null) {
            return node;
        }

        Arrays.stream(children)
                .filter(f -> !IGNORED_DIRS.contains(f.getName()))
                .filter(f -> !f.getName().startsWith("."))
                .sorted(Comparator.comparing((File f) -> !f.isDirectory()).thenComparing(File::getName))
                .forEach(f -> node.getChildren().add(walk(f, repoRoot, totalFiles, javaFiles, javaFilePaths)));

        return node;
    }
}
