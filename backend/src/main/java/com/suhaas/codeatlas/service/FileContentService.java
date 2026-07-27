package com.suhaas.codeatlas.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FileContentService {

    public String readFile(Path repoRoot, String relativePath) {
        Path resolved = repoRoot.resolve(relativePath).normalize();

        // Security check: the resolved path must still live inside repoRoot.
        // Without this, a path like "../../../../etc/passwd" could escape
        // the clone directory entirely.
        if (!resolved.startsWith(repoRoot.normalize())) {
            throw new RepoOperationException("Invalid file path: " + relativePath);
        }

        if (!Files.isRegularFile(resolved)) {
            throw new RepoOperationException("File not found: " + relativePath);
        }

        try {
            return Files.readString(resolved);
        } catch (IOException e) {
            throw new RepoOperationException("Could not read file: " + relativePath, e);
        }
    }
}