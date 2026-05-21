package com.campusnav.controller;

import com.campusnav.graph.WeightedCampusGraph;
import com.campusnav.model.CampusNode;
import com.campusnav.model.RouteResponse;
import com.campusnav.service.GraphLoaderService;
import com.campusnav.service.NavigationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class NavigationController {

    private final NavigationService navigationService;
    private final GraphLoaderService graphLoaderService;

    public NavigationController(NavigationService navigationService,
                                 GraphLoaderService graphLoaderService) {
        this.navigationService = navigationService;
        this.graphLoaderService = graphLoaderService;
    }

    /**
     * Find optimal route between two campus locations.
     *
     * @param from   source node ID (e.g. "hub")
     * @param to     destination node ID (e.g. "health_sciences")
     * @param mode   optimization mode: balanced (default), safe, accessible, distance
     */
    @GetMapping("/route")
    public ResponseEntity<RouteResponse> getRoute(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(defaultValue = "balanced") String mode) {

        RouteResponse response = navigationService.route(from, to, mode);
        return ResponseEntity.ok(response);
    }

    /**
     * List all navigable campus locations.
     */
    @GetMapping("/nodes")
    public ResponseEntity<Collection<CampusNode>> getNodes() {
        WeightedCampusGraph graph = graphLoaderService.getGraph();
        return ResponseEntity.ok(graph.allNodes());
    }

    /**
     * Get a single campus location by ID.
     */
    @GetMapping("/nodes/{id}")
    public ResponseEntity<CampusNode> getNode(@PathVariable String id) {
        return graphLoaderService.getGraph()
            .getNode(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Graph metadata — node/edge count for health dashboards.
     */
    @GetMapping("/graph/stats")
    public ResponseEntity<Map<String, Object>> getGraphStats() {
        WeightedCampusGraph graph = graphLoaderService.getGraph();
        return ResponseEntity.ok(Map.of(
            "nodeCount", graph.nodeCount(),
            "edgeCount", graph.edgeCount(),
            "status", "ready"
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
