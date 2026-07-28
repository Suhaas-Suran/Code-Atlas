package com.suhaas.codeatlas.dto;

import com.suhaas.codeatlas.model.GraphEdge;
import com.suhaas.codeatlas.model.GraphNode;

import java.util.List;

public class GraphResponse {
    private String repoId;
    private List<GraphNode> nodes;
    private List<GraphEdge> edges;

    public GraphResponse() {}

    public GraphResponse(String repoId, List<GraphNode> nodes, List<GraphEdge> edges) {
        this.repoId = repoId;
        this.nodes = nodes;
        this.edges = edges;
    }

    public String getRepoId() { return repoId; }
    public void setRepoId(String repoId) { this.repoId = repoId; }
    public List<GraphNode> getNodes() { return nodes; }
    public void setNodes(List<GraphNode> nodes) { this.nodes = nodes; }
    public List<GraphEdge> getEdges() { return edges; }
    public void setEdges(List<GraphEdge> edges) { this.edges = edges; }
}