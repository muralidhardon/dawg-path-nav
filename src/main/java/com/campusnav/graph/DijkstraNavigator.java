package com.campusnav.graph;

import com.campusnav.model.CampusEdge;

import java.util.*;

/**
 * Dijkstra's shortest-path algorithm over a WeightedCampusGraph.
 *
 * Edge weights encode distance, safety, and accessibility so the path chosen
 * optimizes all three simultaneously — adapted from the CSE 373 implementation
 * to operate on campus-specific edge types and support per-request mode tuning.
 */
public class DijkstraNavigator {

    /**
     * Runs Dijkstra from startId to endId on the supplied graph.
     * Edge weights must already be set on every edge (use EdgeWeightCalculator first).
     *
     * @return ordered list of edges forming the optimal path, empty if unreachable
     */
    public List<CampusEdge> findPath(WeightedCampusGraph graph, String startId, String endId) {
        if (!graph.hasNode(startId) || !graph.hasNode(endId)) {
            return Collections.emptyList();
        }
        if (startId.equals(endId)) {
            return Collections.emptyList();
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, CampusEdge> spt = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(
            Comparator.comparingDouble(v -> dist.getOrDefault(v, Double.MAX_VALUE))
        );

        dist.put(startId, 0.0);
        pq.add(startId);

        while (!pq.isEmpty()) {
            String current = pq.poll();

            if (current.equals(endId)) {
                break;
            }

            double currentDist = dist.getOrDefault(current, Double.MAX_VALUE);

            for (CampusEdge edge : graph.neighborsOf(current)) {
                String neighbor = edge.getToId();
                double newDist = currentDist + edge.getWeight();

                if (newDist < dist.getOrDefault(neighbor, Double.MAX_VALUE)) {
                    dist.put(neighbor, newDist);
                    spt.put(neighbor, edge);
                    pq.remove(neighbor);
                    pq.add(neighbor);
                }
            }
        }

        return reconstructPath(spt, startId, endId);
    }

    private List<CampusEdge> reconstructPath(Map<String, CampusEdge> spt,
                                              String start, String end) {
        if (!spt.containsKey(end)) {
            return Collections.emptyList();
        }

        LinkedList<CampusEdge> path = new LinkedList<>();
        String current = end;

        while (!current.equals(start)) {
            CampusEdge edge = spt.get(current);
            if (edge == null) {
                return Collections.emptyList();
            }
            path.addFirst(edge);
            current = edge.getFromId();

            if (path.size() > spt.size() + 1) {
                return Collections.emptyList();
            }
        }

        return new ArrayList<>(path);
    }
}
