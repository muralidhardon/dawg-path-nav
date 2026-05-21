package com.campusnav.service;

import com.campusnav.graph.EdgeWeightCalculator;
import com.campusnav.graph.WeightedCampusGraph;
import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;
import com.campusnav.repository.NodeRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Loads the campus graph once at startup from the active NodeRepository
 * (local JSON or DynamoDB depending on profile) and caches it in memory.
 * All route requests share the same graph instance.
 */
@Service
public class GraphLoaderService {

    private final NodeRepository nodeRepository;
    private final EdgeWeightCalculator weightCalculator;
    private WeightedCampusGraph graph;

    public GraphLoaderService(NodeRepository nodeRepository,
                               EdgeWeightCalculator weightCalculator) {
        this.nodeRepository = nodeRepository;
        this.weightCalculator = weightCalculator;
    }

    @PostConstruct
    public void init() {
        graph = buildGraph();
    }

    public WeightedCampusGraph getGraph() {
        return graph;
    }

    /**
     * Returns a new graph instance with edge weights tuned to the requested mode.
     * The base graph is immutable; weights are written on cloned edges each call.
     */
    public WeightedCampusGraph getGraphForMode(String mode) {
        List<CampusNode> nodes = nodeRepository.loadNodes();
        List<CampusEdge> edges = nodeRepository.loadEdges();
        weightCalculator.applyWeights(edges, mode);

        WeightedCampusGraph modeGraph = new WeightedCampusGraph();
        nodes.forEach(modeGraph::addNode);
        edges.forEach(modeGraph::addEdge);
        return modeGraph;
    }

    private WeightedCampusGraph buildGraph() {
        List<CampusNode> nodes = nodeRepository.loadNodes();
        List<CampusEdge> edges = nodeRepository.loadEdges();
        weightCalculator.applyWeights(edges, "balanced");

        WeightedCampusGraph g = new WeightedCampusGraph();
        nodes.forEach(g::addNode);
        edges.forEach(g::addEdge);
        return g;
    }
}
