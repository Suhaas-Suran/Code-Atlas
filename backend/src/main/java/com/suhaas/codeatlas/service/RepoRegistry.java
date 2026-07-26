package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.model.IndexedRepository;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v1: a simple in-memory store, good enough for a single-instance demo.
 * If this ever needs to survive restarts or scale past one instance,
 * that's when it graduates to a real datastore - not before.
 */
@Component
public class RepoRegistry {

    private final Map<String, IndexedRepository> repos = new ConcurrentHashMap<>();

    public void save(IndexedRepository repo) {
        repos.put(repo.getRepoId(), repo);
    }

    public Optional<IndexedRepository> findById(String repoId) {
        return Optional.ofNullable(repos.get(repoId));
    }
}
