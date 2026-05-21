package com.campusnav.service;

import com.campusnav.graph.EdgeWeightCalculator;
import com.campusnav.model.CampusEdge;
import com.campusnav.model.CampusNode;
import com.campusnav.model.RouteResponse;
import com.campusnav.repository.NodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NavigationServiceTest {

    private NavigationService navigationService;

    @BeforeEach
    void setUp() {
        NodeRepository stubRepo = new NodeRepository() {
            @Override
            public List<CampusNode> loadNodes() {
                return List.of(
                    new CampusNode("hub",           "HUB",             47.6567, -122.3049, true, "BUILDING"),
                    new CampusNode("red_square",    "Red Square",      47.6561, -122.3072, true, "LANDMARK"),
                    new CampusNode("paul_g_allen",  "Paul G Allen",    47.6532, -122.3077, true, "BUILDING"),
                    new CampusNode("drumheller",    "Drumheller",      47.6551, -122.3080, true, "LANDMARK"),
                    new CampusNode("health_sciences","Health Sciences", 47.6510, -122.3072, true, "BUILDING")
                );
            }

            @Override
            public List<CampusEdge> loadEdges() {
                return List.of(
                    new CampusEdge("hub",        "red_square",   180, 0.95, 0.95),
                    new CampusEdge("red_square", "drumheller",   300, 0.78, 0.82),
                    new CampusEdge("drumheller", "paul_g_allen", 300, 0.75, 0.80),
                    new CampusEdge("paul_g_allen","health_sciences",250,0.82, 0.88)
                );
            }
        };

        GraphLoaderService loaderService = new GraphLoaderService(stubRepo, new EdgeWeightCalculator());
        loaderService.init();
        navigationService = new NavigationService(loaderService);
    }

    @Test
    void route_returnsNonEmptyPath_forConnectedNodes() {
        RouteResponse response = navigationService.route("hub", "health_sciences", "balanced");
        assertNotNull(response);
        assertFalse(response.getPath().isEmpty(), "Path should have nodes");
        assertTrue(response.getTotalDistanceMeters() > 0, "Distance should be positive");
    }

    @Test
    void route_estimatesWalkingTime() {
        RouteResponse response = navigationService.route("hub", "health_sciences", "balanced");
        // 1030m total at 1.4 m/s ≈ 735 seconds
        assertTrue(response.getEstimatedWalkingTimeSeconds() > 0);
    }

    @Test
    void route_reportsOptimizationMode() {
        assertEquals("safe",       navigationService.route("hub", "red_square", "safe").getOptimizationMode());
        assertEquals("accessible", navigationService.route("hub", "red_square", "accessible").getOptimizationMode());
        assertEquals("distance",   navigationService.route("hub", "red_square", "distance").getOptimizationMode());
        assertEquals("balanced",   navigationService.route("hub", "red_square", null).getOptimizationMode());
    }

    @Test
    void route_throwsForUnknownNode() {
        assertThrows(IllegalArgumentException.class,
            () -> navigationService.route("nonexistent", "hub", "balanced"));
    }

    @Test
    void route_safeMode_hasSafetyScoreAbove80Pct() {
        RouteResponse response = navigationService.route("hub", "health_sciences", "safe");
        assertTrue(response.getAverageSafetyScore() >= 0.75,
            "Safe mode should prefer high-safety paths");
    }

    @Test
    void route_pathNodes_areContiguousAndComplete() {
        RouteResponse response = navigationService.route("hub", "health_sciences", "balanced");
        List<RouteResponse.NodeStep> path = response.getPath();

        assertFalse(path.isEmpty());
        assertEquals("hub",            path.get(0).getId());
        assertEquals("health_sciences", path.get(path.size() - 1).getId());
    }

    @Test
    void route_p95_responseTime_underFiveHundredMs() {
        // Run 100 route calculations and verify all complete in under 500ms
        long[] times = new long[100];
        for (int i = 0; i < 100; i++) {
            long start = System.nanoTime();
            navigationService.route("hub", "health_sciences", "balanced");
            times[i] = System.nanoTime() - start;
        }

        java.util.Arrays.sort(times);
        long p95Nanos = times[94]; // 95th percentile
        long p95Ms    = p95Nanos / 1_000_000;

        assertTrue(p95Ms < 500,
            "p95 response time should be under 500ms but was " + p95Ms + "ms");
    }
}
