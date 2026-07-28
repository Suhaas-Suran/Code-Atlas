package com.suhaas.codeatlas.model;

public class GraphNode {
    private String id;          // use the qualified class name as the id
    private String label;       // simple class name, for display
    private String kind;        // CLASS / INTERFACE / ENUM
    private String packageName;

    public GraphNode() {}

    public GraphNode(String id, String label, String kind, String packageName) {
        this.id = id;
        this.label = label;
        this.kind = kind;
        this.packageName = packageName;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
}