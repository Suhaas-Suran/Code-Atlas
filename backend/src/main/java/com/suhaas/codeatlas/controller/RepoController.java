package com.suhaas.codeatlas.controller;

import com.suhaas.codeatlas.dto.ClassesResponse;
import com.suhaas.codeatlas.dto.RepoImportRequest;
import com.suhaas.codeatlas.dto.RepoImportResponse;
import com.suhaas.codeatlas.model.IndexedRepository;
import com.suhaas.codeatlas.service.FileContentService;
import com.suhaas.codeatlas.service.RepoImportService;
import com.suhaas.codeatlas.service.RepoRegistry;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/repos")
@CrossOrigin(origins = "${code-atlas.cors.allowed-origin}")
public class RepoController {

    private final RepoImportService repoImportService;
    private final RepoRegistry repoRegistry;
    private final FileContentService fileContentService;

    public RepoController(RepoImportService repoImportService,
                          RepoRegistry repoRegistry,
                          FileContentService fileContentService) {
        this.repoImportService = repoImportService;
        this.repoRegistry = repoRegistry;
        this.fileContentService = fileContentService;
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public RepoImportResponse importRepo(@Valid @RequestBody RepoImportRequest request) {
        IndexedRepository repo = repoImportService.importRepository(request.getGithubUrl());
        return toResponse(repo);
    }

    @GetMapping("/{repoId}")
    public RepoImportResponse getRepo(@PathVariable String repoId) {
        IndexedRepository repo = findOrThrow(repoId);
        return toResponse(repo);
    }

    @GetMapping("/{repoId}/classes")
    public ClassesResponse getClasses(@PathVariable String repoId) {
        IndexedRepository repo = findOrThrow(repoId);
        return new ClassesResponse(repoId, repo.getParsedClasses(), repo.getParseFailures());
    }

    @GetMapping("/{repoId}/files")
    public String getFileContent(@PathVariable String repoId, @RequestParam String path) {
        IndexedRepository repo = findOrThrow(repoId);
        return fileContentService.readFile(repo.getLocalPath(), path);
    }

    private IndexedRepository findOrThrow(String repoId) {
        return repoRegistry.findById(repoId)
                .orElseThrow(() -> new RepoNotFoundException(repoId));
    }

    private RepoImportResponse toResponse(IndexedRepository repo) {
        return new RepoImportResponse(
                repo.getRepoId(),
                repo.getGithubUrl(),
                repo.getStatus().name(),
                repo.getTotalFiles(),
                repo.getJavaFileCount(),
                repo.getFileTree()
        );
    }
}
