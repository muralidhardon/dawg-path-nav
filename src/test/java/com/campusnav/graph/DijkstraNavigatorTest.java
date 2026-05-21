package com.campusnav.graph;

import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DijkstraNavigatorTest {

    private DijkstraNavigator navigator;
    private WeightedCampusGraph graph;

    @BeforeEach
    void setUp() {
        navigator = new DijkstraNavigator();
        graph = new WeightedCampusGraph();

        // A – B – C – D  (linear path, all weight 1.0)
        //         |
        //         E  (shortcut: A–E weight 0.5, E–D weight 0.5)
        addNode("A"); addNode("B"); addNode("C"); addNode("D"); addNode("E");

        addEdge("A", "B", 1.0);
        addEdge("B", "C", 1.0);
        addEdge("C", "D", 1.0);
        addEdge("A", "E", 0.5);
        addEdge("E", "D", 0.5);
    }

    @Test
    void findsShortestPath_prefersLowerWeight() {
        List<CampusEdge> path = navigator.findPath(graph, "A", "D");

        // A→E→D has total weight 1.0; A→B→C→D has total weight 3.0
        assertFalse(path.isEmpty(), "Should find a path");
        assertEquals(2, path.size(), "Shortest path should be 2 edges (A→E→D)");
        assertEquals("A", path.get(0).getFromId());
        assertEquals("E", path.get(0).getToId());
        assertEquals("D", path.get(1).getToId());
    }

    @Test
    void sameStartAndEnd_returnsEmptyPath() {
        List<CampusEdge> path = navigator.findPath(graph, "A", "A");
        assertTrue(path.isEmpty(), "Same-start-and-end should return empty path");
    }

    @Test
    void unknownNode_returnsEmptyPath() {
        List<CampusEdge> path = navigator.findPath(graph, "A", "NONEXISTENT");
        assertTrue(path.isEmpty(), "Unknown destination should return empty path");
    }

    @Test
    void disconnectedGraph_returnsEmptyPath() {
        addNode("X"); // isolated node, no edges
        List<CampusEdge> path = navigator.findPath(graph, "A", "X");
        assertTrue(path.isEmpty(), "Disconnected node should be unreachable");
    }

    @Test
    void singleEdgePath_works() {
        List<CampusEdge> path = navigator.findPath(graph, "A", "B");
        assertEquals(1, path.size());
        assertEquals("A", path.get(0).getFromId());
        assertEquals("B", path.get(0).getToId());
    }

    @Test
    void reversePath_works() {
        List<CampusEdge> forward = navigator.findPath(graph, "A", "D");
        List<CampusEdge> reverse = navigator.findPath(graph, "D", "A");

        // Both should be 2 edges (graph is undirected, symmetric shortcut exists)
        assertEquals(forward.size(), reverse.size(),
            "Reverse path should be same length (symmetric graph)");
    }

    @Test
    void pathEdgesAreContiguous() {
        List<CampusEdge> path = navigator.findPath(graph, "A", "D");
        for (int i = 0; i < path.size() - 1; i++) {
            assertEquals(path.get(i).getToId(), path.get(i + 1).getFromId(),
                "Consecutive edges must share a vertex");
        }
    }

    // --- helpers ---

    private void addNode(String id) {
        graph.addNode(new CampusNode(id, id, 0, 0, true, "TEST"));
    }

    private void addEdge(String from, String to, double weight) {
        CampusEdge edge = new CampusEdge(from, to, weight * 100, 0.9, 0.9);
        edge.setWeight(weight);
        graph.addEdge(edge);
    }
}
