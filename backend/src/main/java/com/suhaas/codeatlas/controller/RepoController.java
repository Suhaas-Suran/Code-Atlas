package com.suhaas.codeatlas.controller;

import com.suhaas.codeatlas.dto.*;
import com.suhaas.codeatlas.model.SearchResult;
import com.suhaas.codeatlas.service.StatsService;
import com.suhaas.codeatlas.model.IndexedRepository;
import com.suhaas.codeatlas.service.FileContentService;
import com.suhaas.codeatlas.service.RepoImportService;
import com.suhaas.codeatlas.service.RepoRegistry;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.suhaas.codeatlas.service.DependencyGraphService;
import com.suhaas.codeatlas.service.SearchService;

import java.util.List;

@RestController
@RequestMapping("/api/repos")
@CrossOrigin(origins = "${code-atlas.cors.allowed-origin}")
public class RepoController {

    private final RepoImportService repoImportService;
    private final RepoRegistry repoRegistry;
    private final FileContentService fileContentService;
    private final StatsService statsService;
    private final DependencyGraphService dependencyGraphService;
    private final SearchService searchService;

    public RepoController(RepoImportService repoImportService,
                          RepoRegistry repoRegistry,
                          FileContentService fileContentService,
                          StatsService statsService,
                          DependencyGraphService dependencyGraphService,
                          SearchService searchService) {
        this.repoImportService = repoImportService;
        this.repoRegistry = repoRegistry;
        this.fileContentService = fileContentService;
        this.statsService = statsService;
        this.dependencyGraphService = dependencyGraphService;
        this.searchService = searchService;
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

    @GetMapping("/{repoId}/stats")
    public RepoStatsResponse getStats(@PathVariable String repoId) {
        IndexedRepository repo = findOrThrow(repoId);
        return statsService.computeStats(repo);
    }

    @GetMapping("/{repoId}/graph")
    public GraphResponse getGraph(@PathVariable String repoId) {
        IndexedRepository repo = findOrThrow(repoId);
        DependencyGraphService.Graph graph = dependencyGraphService.buildGraph(repo.getParsedClasses());
        return new GraphResponse(repoId, graph.nodes, graph.edges);
    }

    @GetMapping("/{repoId}/search")
    public SearchResponse searchRepo(@PathVariable String repoId, @RequestParam String q) {
        IndexedRepository repo = findOrThrow(repoId);
        List<SearchResult> results = searchService.search(repo.getParsedClasses(), q);
        return new SearchResponse(repoId, q, results);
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
