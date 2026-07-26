package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.model.IndexedRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class RepoImportService {

    private static final Logger log = LoggerFactory.getLogger(RepoImportService.class);

    private final CloneService cloneService;
    private final FileIndexService fileIndexService;
    private final JavaParsingService javaParsingService;
    private final RepoRegistry repoRegistry;

    public RepoImportService(CloneService cloneService,
                             FileIndexService fileIndexService,
                             JavaParsingService javaParsingService,
                             RepoRegistry repoRegistry) {
        this.cloneService = cloneService;
        this.fileIndexService = fileIndexService;
        this.javaParsingService = javaParsingService;
        this.repoRegistry = repoRegistry;
    }


    public IndexedRepository importRepository(String githubUrl) {
        String repoId = cloneService.newRepoId();
        Path localPath = cloneService.cloneRepository(githubUrl, repoId);

        IndexedRepository repo = new IndexedRepository(repoId, githubUrl, localPath);
        repoRegistry.save(repo);

        repo.setStatus(IndexedRepository.Status.INDEXING);
        FileIndexService.IndexResult indexResult = fileIndexService.buildFileTree(localPath);

        repo.setFileTree(indexResult.tree);
        repo.setTotalFiles(indexResult.totalFiles);
        repo.setJavaFileCount(indexResult.javaFileCount);

        repo.setStatus(IndexedRepository.Status.PARSING);
        JavaParsingService.ParsingResult parsingResult =
                javaParsingService.parseFiles(localPath, indexResult.javaFilePaths);

        repo.setParsedClasses(parsingResult.classes);
        repo.setParseFailures(parsingResult.failures);
        repo.setStatus(IndexedRepository.Status.READY);

        log.info("Indexed {} files ({} Java) for repo {} - parsed {} classes, {} parse failures",
                indexResult.totalFiles, indexResult.javaFileCount, repoId,
                parsingResult.classes.size(), parsingResult.failures.size());

        return repo;
    }
}
