package com.suhaas.codeatlas.controller;

public class RepoNotFoundException extends RuntimeException {

    public RepoNotFoundException(String repoId) {
        super("No repository found with id: " + repoId);
    }
}
