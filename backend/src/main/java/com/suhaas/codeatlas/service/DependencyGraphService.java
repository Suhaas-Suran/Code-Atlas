package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.model.GraphEdge;
import com.suhaas.codeatlas.model.GraphNode;
import com.suhaas.codeatlas.model.ParsedClass;
import com.suhaas.codeatlas.model.ParsedField;
import com.suhaas.codeatlas.model.ParsedMethod;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DependencyGraphService {

    // Pulls identifier-like tokens out of a type string, e.g. "Map<String, List<Pet>>" -> [Map, String, List, Pet]
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");

    public static class Graph {
        public final List<GraphNode> nodes;
        public final List<GraphEdge> edges;

        public Graph(List<GraphNode> nodes, List<GraphEdge> edges) {
            this.nodes = nodes;
            this.edges = edges;
        }
    }

    public Graph buildGraph(List<ParsedClass> classes) {
        // Group by simple name so type-string tokens (which are simple names) can be resolved.
        Map<String, List<ParsedClass>> bySimpleName = new HashMap<>();
        for (ParsedClass c : classes) {
            bySimpleName.computeIfAbsent(c.getName(), k -> new ArrayList<>()).add(c);
        }

        List<GraphNode> nodes = new ArrayList<>();
        for (ParsedClass c : classes) {
            nodes.add(new GraphNode(c.getQualifiedName(), c.getName(), c.getKind().name(), c.getPackageName()));
        }

        // Dedup edges: multiple fields/methods can reference the same target class.
        Set<String> edgeKeys = new LinkedHashSet<>();
        List<GraphEdge> edges = new ArrayList<>();

        for (ParsedClass c : classes) {
            if (c.getSuperclass() != null) {
                addEdgeIfResolvable(c, c.getSuperclass(), "EXTENDS", bySimpleName, edgeKeys, edges);
            }
            for (String iface : c.getImplementedInterfaces()) {
                addEdgeIfResolvable(c, iface, "IMPLEMENTS", bySimpleName, edgeKeys, edges);
            }
            for (String typeRef : collectTypeReferences(c)) {
                addEdgeIfResolvable(c, typeRef, "USES", bySimpleName, edgeKeys, edges);
            }
        }

        return new Graph(nodes, edges);
    }

    /** Gathers every raw type string from a class's fields and methods (param types + return type). */
    private List<String> collectTypeReferences(ParsedClass c) {
        List<String> refs = new ArrayList<>();
        for (ParsedField f : c.getFields()) {
            refs.add(f.getType());
        }
        for (ParsedMethod m : c.getMethods()) {
            refs.add(m.getReturnType());
            refs.addAll(m.getParameterTypes());
        }
        return refs;
    }

    private void addEdgeIfResolvable(ParsedClass source, String typeRef, String edgeType,
                                     Map<String, List<ParsedClass>> bySimpleName,
                                     Set<String> edgeKeys, List<GraphEdge> edges) {
        for (String token : extractTokens(typeRef)) {
            if (token.equals(source.getName())) continue; // skip self-references

            String targetQualifiedName = resolve(token, source, bySimpleName);
            if (targetQualifiedName == null) continue; // not a class in this repo - ignore (String, List, etc.)

            String key = source.getQualifiedName() + "|" + targetQualifiedName + "|" + edgeType;
            if (edgeKeys.add(key)) { // Set.add returns false if already present - dedup for free
                edges.add(new GraphEdge(source.getQualifiedName(), targetQualifiedName, edgeType));
            }
        }
    }

    private List<String> extractTokens(String typeString) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = IDENTIFIER.matcher(typeString);
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return tokens;
    }

    private String resolve(String simpleName, ParsedClass source, Map<String, List<ParsedClass>> bySimpleName) {
        List<ParsedClass> candidates = bySimpleName.get(simpleName);
        if (candidates == null || candidates.isEmpty()) {
            return null; // not one of our parsed classes - e.g. String, List, LocalDate
        }
        if (candidates.size() == 1) {
            return candidates.get(0).getQualifiedName();
        }
        // Ambiguous: same simple name in multiple packages. Use this class's own
        // imports to disambiguate - if one import matches a candidate exactly, trust it.
        for (String imp : source.getImports()) {
            for (ParsedClass candidate : candidates) {
                if (imp.equals(candidate.getQualifiedName())) {
                    return candidate.getQualifiedName();
                }
            }
        }
        // Still ambiguous - fall back to the first candidate rather than dropping the edge.
        // A known limitation, worth being upfront about rather than silently guessing "correctly".
        return candidates.get(0).getQualifiedName();
    }
}