package com.campusnav.graph;

import com.campusnav.model.CampusEdge;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Computes composite edge weights from distance, safety, and accessibility signals.
 * Weight formula: w = distFactor*(dist/maxDist) + safetyFactor*(1-safety) + accessFactor*(1-access)
 *
 * Lower weight = more preferred path for Dijkstra.
 */
@Component
public class EdgeWeightCalculator {

    private static final double MAX_DISTANCE_METERS = 600.0;

    // Mode factor tuples: {distanceWeight, safetyWeight, accessibilityWeight}
    private static final double[] BALANCED    = {0.30, 0.40, 0.30};
    private static final double[] SAFE        = {0.10, 0.70, 0.20};
    private static final double[] ACCESSIBLE  = {0.10, 0.20, 0.70};
    private static final double[] DISTANCE    = {1.00, 0.00, 0.00};

    public double compute(CampusEdge edge, String mode) {
        double[] factors = factorsFor(mode);
        double normalizedDist = Math.min(edge.getDistanceMeters() / MAX_DISTANCE_METERS, 1.0);
        double safetyCost = 1.0 - edge.getSafetyScore();
        double accessCost = 1.0 - edge.getAccessibilityScore();
        return factors[0] * normalizedDist + factors[1] * safetyCost + factors[2] * accessCost;
    }

    public void applyWeights(List<CampusEdge> edges, String mode) {
        for (CampusEdge edge : edges) {
            edge.setWeight(compute(edge, mode));
        }
    }

    private double[] factorsFor(String mode) {
        if (mode == null) return BALANCED;
        return switch (mode.toLowerCase()) {
            case "safe"       -> SAFE;
            case "accessible" -> ACCESSIBLE;
            case "distance"   -> DISTANCE;
            default           -> BALANCED;
        };
    }
}
