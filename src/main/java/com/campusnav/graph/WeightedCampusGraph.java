package com.campusnav.graph;

import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;

import java.util.*;

/**
 * Adjacency-list undirected weighted graph of campus locations.
 * Each CampusEdge carries distance, safety, and accessibility scores;
 * the Dijkstra weight is set separately by EdgeWeightCalculator.
 */
public class WeightedCampusGraph {

    private final Map<String, CampusNode> nodes = new HashMap<>();
    private final Map<String, List<CampusEdge>> adjacency = new HashMap<>();
    private final List<CampusEdge> allEdges = new ArrayList<>();

    public void addNode(CampusNode node) {
        nodes.put(node.getId(), node);
        adjacency.putIfAbsent(node.getId(), new ArrayList<>());
    }

    public void addEdge(CampusEdge edge) {
        allEdges.add(edge);
        adjacency.computeIfAbsent(edge.getFromId(), k -> new ArrayList<>()).add(edge);
        adjacency.computeIfAbsent(edge.getToId(), k -> new ArrayList<>()).add(edge.reversed());
    }

    public List<CampusEdge> neighborsOf(String nodeId) {
        return adjacency.getOrDefault(nodeId, Collections.emptyList());
    }

    public Optional<CampusNode> getNode(String id) {
        return Optional.ofNullable(nodes.get(id));
    }

    public Collection<CampusNode> allNodes() {
        return Collections.unmodifiableCollection(nodes.values());
    }

    public List<CampusEdge> allEdges() {
        return Collections.unmodifiableList(allEdges);
    }

    public boolean hasNode(String id) {
        return nodes.containsKey(id);
    }

    public int nodeCount() { return nodes.size(); }
    public int edgeCount() { return allEdges.size(); }
}
