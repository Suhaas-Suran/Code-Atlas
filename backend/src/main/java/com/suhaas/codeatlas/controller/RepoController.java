package com.suhaas.codeatlas.controller;

import com.suhaas.codeatlas.dto.ClassesResponse;
import com.suhaas.codeatlas.dto.RepoImportRequest;
import com.suhaas.codeatlas.dto.RepoImportResponse;
import com.suhaas.codeatlas.model.IndexedRepository;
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

    public RepoController(RepoImportService repoImportService, RepoRegistry repoRegistry) {
        this.repoImportService = repoImportService;
        this.repoRegistry = repoRegistry;
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public RepoImportResponse importRepo(@Valid @RequestBody RepoImportRequest request) {
        IndexedRepository repo = repoImportService.importRepository(request.getGithubUrl());
        return toResponse(repo);
    }

    @GetMapping("/{repoId}")
    public RepoImportResponse getRepo(@PathVariable String repoId) {
        IndexedRepository repo = repoRegistry.findById(repoId)
                .orElseThrow(() -> new RepoNotFoundException(repoId));
        return toResponse(repo);
    }

    @GetMapping("/{repoId}/classes")
    public ClassesResponse getClasses(@PathVariable String repoId) {
        IndexedRepository repo = repoRegistry.findById(repoId)
                .orElseThrow(() -> new RepoNotFoundException(repoId));
        return new ClassesResponse(repoId, repo.getParsedClasses(), repo.getParseFailures());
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
