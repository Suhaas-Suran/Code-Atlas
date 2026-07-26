package com.suhaas.codeatlas.model;

public class ParseFailure {
    private String filePath;
    private String errorMessage;

    public ParseFailure() {}
    public ParseFailure(String filePath, String errorMessage) {
        this.filePath = filePath;
        this.errorMessage = errorMessage;
    }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}