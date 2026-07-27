package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.dto.RepoStatsResponse;
import com.suhaas.codeatlas.model.IndexedRepository;
import com.suhaas.codeatlas.model.ParsedClass;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {

    public RepoStatsResponse computeStats(IndexedRepository repo) {
        List<ParsedClass> classes = repo.getParsedClasses();

        long classCount = classes.stream()
                .filter(c -> c.getKind() == ParsedClass.Kind.CLASS)
                .count();

        long interfaceCount = classes.stream()
                .filter(c -> c.getKind() == ParsedClass.Kind.INTERFACE)
                .count();

        long enumCount = classes.stream()
                .filter(c -> c.getKind() == ParsedClass.Kind.ENUM)
                .count();

        long controllerCount = classes.stream()
                .filter(c -> c.getName().endsWith("Controller"))
                .count();

        long serviceCount = classes.stream()
                .filter(c -> c.getName().endsWith("Service"))
                .count();

        long repositoryCount = classes.stream()
                .filter(c -> c.getName().endsWith("Repository"))
                .count();

        return new RepoStatsResponse(
                repo.getRepoId(),
                repo.getTotalFiles(),
                repo.getJavaFileCount(),
                (int) classCount,
                (int) interfaceCount,
                (int) enumCount,
                (int) controllerCount,
                (int) serviceCount,
                (int) repositoryCount
        );
    }
}