package com.suhaas.codeatlas.dto;

import com.suhaas.codeatlas.model.ParseFailure;
import com.suhaas.codeatlas.model.ParsedClass;

import java.util.List;

public class ClassesResponse {
    private String repoId;
    private List<ParsedClass> classes;
    private List<ParseFailure> parseFailures;

    public ClassesResponse() {}
    public ClassesResponse(String repoId, List<ParsedClass> classes, List<ParseFailure> parseFailures) {
        this.repoId = repoId;
        this.classes = classes;
        this.parseFailures = parseFailures;
    }

    public String getRepoId() { return repoId; }
    public void setRepoId(String repoId) { this.repoId = repoId; }
    public List<ParsedClass> getClasses() { return classes; }
    public void setClasses(List<ParsedClass> classes) { this.classes = classes; }
    public List<ParseFailure> getParseFailures() { return parseFailures; }
    public void setParseFailures(List<ParseFailure> parseFailures) { this.parseFailures = parseFailures; }
}