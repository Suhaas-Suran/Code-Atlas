package com.suhaas.codeatlas.service;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class CloneService {

    private static final Logger log = LoggerFactory.getLogger(CloneService.class);

    private final Path baseDir;

    public CloneService(@Value("${code-atlas.clone.base-dir}") String baseDir) {
        this.baseDir = Paths.get(baseDir);
    }

    /**
     * Shallow-clones the given public GitHub repo URL into a fresh directory
     * under the configured base dir. Returns the local path it was cloned to.
     */
    public Path cloneRepository(String githubUrl, String repoId) {
        Path targetDir = baseDir.resolve(repoId);

        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new RepoOperationException("Could not create clone base directory: " + baseDir, e);
        }

        log.info("Cloning {} into {}", githubUrl, targetDir);

        try (Git git = Git.cloneRepository()
                .setURI(normalize(githubUrl))
                .setDirectory(targetDir.toFile())
                .setDepth(1) // shallow clone - we only need the latest snapshot for v1
                .setCloneAllBranches(false)
                .call()) {

            log.info("Clone complete: {}", targetDir);
            return targetDir;

        } catch (GitAPIException e) {
            deleteQuietly(targetDir.toFile());
            throw new RepoOperationException(
                    "Failed to clone repository. Check that the URL points to a public GitHub repo: " + githubUrl, e);
        }
    }

    private String normalize(String githubUrl) {
        String url = githubUrl.trim();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.endsWith(".git")) {
            url = url + ".git";
        }
        return url;
    }

    private void deleteQuietly(File dir) {
        if (!dir.exists()) {
            return;
        }
        try (Stream<Path> paths = Files.walk(dir.toPath())) {
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException ignored) {
                            // best-effort cleanup; not worth failing the request over
                        }
                    });
        } catch (IOException ignored) {
            // best-effort cleanup; not worth failing the request over
        }
    }

    public String newRepoId() {
        return UUID.randomUUID().toString();
    }
}
