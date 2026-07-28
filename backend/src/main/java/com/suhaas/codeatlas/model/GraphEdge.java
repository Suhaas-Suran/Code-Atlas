package com.suhaas.codeatlas.model;

public class GraphEdge {
    private String source;      // node id
    private String target;      // node id
    private String type;        // EXTENDS / IMPLEMENTS / USES

    public GraphEdge() {}

    public GraphEdge(String source, String target, String type) {
        this.source = source;
        this.target = target;
        this.type = type;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}