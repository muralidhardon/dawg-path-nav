package com.campusnav.model;

public class CampusEdge {
    private String fromId;
    private String toId;
    private double distanceMeters;
    private double safetyScore;       // 0.0–1.0 (higher = safer)
    private double accessibilityScore; // 0.0–1.0 (higher = more accessible)
    private double weight;             // computed composite weight for Dijkstra

    public CampusEdge() {}

    public CampusEdge(String fromId, String toId, double distanceMeters,
                      double safetyScore, double accessibilityScore) {
        this.fromId = fromId;
        this.toId = toId;
        this.distanceMeters = distanceMeters;
        this.safetyScore = safetyScore;
        this.accessibilityScore = accessibilityScore;
    }

    public CampusEdge reversed() {
        CampusEdge rev = new CampusEdge(toId, fromId, distanceMeters, safetyScore, accessibilityScore);
        rev.setWeight(this.weight);
        return rev;
    }

    public String getFromId() { return fromId; }
    public void setFromId(String fromId) { this.fromId = fromId; }

    public String getToId() { return toId; }
    public void setToId(String toId) { this.toId = toId; }

    public double getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(double distanceMeters) { this.distanceMeters = distanceMeters; }

    public double getSafetyScore() { return safetyScore; }
    public void setSafetyScore(double safetyScore) { this.safetyScore = safetyScore; }

    public double getAccessibilityScore() { return accessibilityScore; }
    public void setAccessibilityScore(double accessibilityScore) {
        this.accessibilityScore = accessibilityScore;
    }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
}
