package com.campusnav.graph;

import com.campusnav.model.CampusEdge;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EdgeWeightCalculatorTest {

    private EdgeWeightCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new EdgeWeightCalculator();
    }

    @Test
    void balancedMode_producesCompositeWeight() {
        CampusEdge edge = new CampusEdge("a", "b", 300, 0.9, 0.9);
        double weight = calculator.compute(edge, "balanced");
        assertTrue(weight > 0, "Weight should be positive");
        assertTrue(weight < 1, "Weight should be less than 1 for reasonable inputs");
    }

    @Test
    void safeMode_penalizesUnsafeEdgesMore() {
        CampusEdge safe   = new CampusEdge("a", "b", 200, 0.95, 0.80);
        CampusEdge unsafe = new CampusEdge("a", "b", 200, 0.50, 0.80);

        double safeWeight   = calculator.compute(safe,   "safe");
        double unsafeWeight = calculator.compute(unsafe, "safe");

        assertTrue(unsafeWeight > safeWeight,
            "Unsafe edge should have higher weight under safe mode");
    }

    @Test
    void accessibleMode_penalizesInaccessibleEdgesMore() {
        CampusEdge accessible   = new CampusEdge("a", "b", 200, 0.80, 0.95);
        CampusEdge inaccessible = new CampusEdge("a", "b", 200, 0.80, 0.40);

        double accessWeight      = calculator.compute(accessible,   "accessible");
        double inaccessWeight    = calculator.compute(inaccessible, "accessible");

        assertTrue(inaccessWeight > accessWeight,
            "Inaccessible edge should have higher weight under accessible mode");
    }

    @Test
    void distanceMode_ignoresSafetyAndAccessibility() {
        CampusEdge e1 = new CampusEdge("a", "b", 300, 0.10, 0.10);
        CampusEdge e2 = new CampusEdge("a", "b", 300, 0.99, 0.99);

        double w1 = calculator.compute(e1, "distance");
        double w2 = calculator.compute(e2, "distance");

        assertEquals(w1, w2, 1e-9,
            "Distance-only mode should ignore safety and accessibility scores");
    }

    @Test
    void nullMode_defaultsToBalanced() {
        CampusEdge edge = new CampusEdge("a", "b", 200, 0.85, 0.85);
        double nullWeight     = calculator.compute(edge, null);
        double balancedWeight = calculator.compute(edge, "balanced");
        assertEquals(balancedWeight, nullWeight, 1e-9,
            "Null mode should behave identically to balanced");
    }

    @Test
    void veryLongEdge_cappedAtMaxDistance() {
        CampusEdge shortEdge = new CampusEdge("a", "b", 300,  0.9, 0.9);
        CampusEdge longEdge  = new CampusEdge("a", "b", 1200, 0.9, 0.9);
        CampusEdge veryLong  = new CampusEdge("a", "b", 5000, 0.9, 0.9);

        double wLong     = calculator.compute(longEdge,  "distance");
        double wVeryLong = calculator.compute(veryLong,  "distance");

        assertEquals(wLong, wVeryLong, 1e-9,
            "Distance weight should cap at 1.0 beyond max normalization distance");
    }
}
