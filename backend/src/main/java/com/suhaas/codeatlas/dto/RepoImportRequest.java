package com.suhaas.codeatlas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RepoImportRequest {

    @NotBlank(message = "githubUrl is required")
    @Pattern(
            regexp = "^https://github\\.com/[\\w.-]+/[\\w.-]+(\\.git)?/?$",
            message = "must be a valid public GitHub repository URL, e.g. https://github.com/owner/repo"
    )
    private String githubUrl;

    public RepoImportRequest() {
    }

    public RepoImportRequest(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
