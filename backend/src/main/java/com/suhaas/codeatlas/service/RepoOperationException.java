package com.suhaas.codeatlas.service;

public class RepoOperationException extends RuntimeException {

    public RepoOperationException(String message) {
        super(message);
    }

    public RepoOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
