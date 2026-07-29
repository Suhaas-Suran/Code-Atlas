package com.suhaas.codeatlas.dto;

import com.suhaas.codeatlas.model.SearchResult;
import java.util.List;

public class SearchResponse {
    private String repoId;
    private String query;
    private List<SearchResult> results;

    public SearchResponse() {}

    public SearchResponse(String repoId, String query, List<SearchResult> results) {
        this.repoId = repoId;
        this.query = query;
        this.results = results;
    }

    public String getRepoId() { return repoId; }
    public void setRepoId(String repoId) { this.repoId = repoId; }
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public List<SearchResult> getResults() { return results; }
    public void setResults(List<SearchResult> results) { this.results = results; }
}
