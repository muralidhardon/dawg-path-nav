package com.campusnav.model;

public class EnvironmentDataPoint {
    private String edgeId;
    private String date;
    private double avgLighting;       // lux, normalized 0–1
    private double avgCrowdDensity;   // 0–1
    private double surfaceCondition;  // 0–1
    private double securityCoverage;  // 0–1
    private double derivedSafetyScore;
    private double derivedAccessibilityScore;

    public EnvironmentDataPoint() {}

    public EnvironmentDataPoint(String edgeId, String date, double avgLighting,
                                 double avgCrowdDensity, double surfaceCondition,
                                 double securityCoverage) {
        this.edgeId = edgeId;
        this.date = date;
        this.avgLighting = avgLighting;
        this.avgCrowdDensity = avgCrowdDensity;
        this.surfaceCondition = surfaceCondition;
        this.securityCoverage = securityCoverage;
        this.derivedSafetyScore = (avgLighting * 0.4) + (securityCoverage * 0.4) + ((1 - avgCrowdDensity) * 0.2);
        this.derivedAccessibilityScore = (surfaceCondition * 0.6) + (avgLighting * 0.4);
    }

    public String getEdgeId() { return edgeId; }
    public void setEdgeId(String edgeId) { this.edgeId = edgeId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getAvgLighting() { return avgLighting; }
    public void setAvgLighting(double avgLighting) { this.avgLighting = avgLighting; }

    public double getAvgCrowdDensity() { return avgCrowdDensity; }
    public void setAvgCrowdDensity(double avgCrowdDensity) { this.avgCrowdDensity = avgCrowdDensity; }

    public double getSurfaceCondition() { return surfaceCondition; }
    public void setSurfaceCondition(double surfaceCondition) { this.surfaceCondition = surfaceCondition; }

    public double getSecurityCoverage() { return securityCoverage; }
    public void setSecurityCoverage(double securityCoverage) { this.securityCoverage = securityCoverage; }

    public double getDerivedSafetyScore() { return derivedSafetyScore; }
    public void setDerivedSafetyScore(double derivedSafetyScore) {
        this.derivedSafetyScore = derivedSafetyScore;
    }

    public double getDerivedAccessibilityScore() { return derivedAccessibilityScore; }
    public void setDerivedAccessibilityScore(double derivedAccessibilityScore) {
        this.derivedAccessibilityScore = derivedAccessibilityScore;
    }
}
