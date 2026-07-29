package com.suhaas.codeatlas.model;

public class SearchResult {

    public enum Type {
        CLASS,
        METHOD,
        FILE
    }

    private Type type;
    private String label;       // what to display: class name, "methodName (in ClassName)", or file name
    private String filePath;    // always populated - this is what lets the frontend jump to the right file
    private String className;   // populated for CLASS and METHOD matches, null for plain FILE matches

    public SearchResult() {}

    public SearchResult(Type type, String label, String filePath, String className) {
        this.type = type;
        this.label = label;
        this.filePath = filePath;
        this.className = className;
    }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}