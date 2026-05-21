package com.campusnav.model;

import java.util.List;

public class RouteResponse {
    private List<NodeStep> path;
    private double totalDistanceMeters;
    private int estimatedWalkingTimeSeconds;
    private int timeSavedSeconds;
    private double averageSafetyScore;
    private double averageAccessibilityScore;
    private String optimizationMode;
    private int nodeCount;

    public RouteResponse() {}

    public List<NodeStep> getPath() { return path; }
    public void setPath(List<NodeStep> path) {
        this.path = path;
        this.nodeCount = path != null ? path.size() : 0;
    }

    public double getTotalDistanceMeters() { return totalDistanceMeters; }
    public void setTotalDistanceMeters(double totalDistanceMeters) {
        this.totalDistanceMeters = totalDistanceMeters;
    }

    public int getEstimatedWalkingTimeSeconds() { return estimatedWalkingTimeSeconds; }
    public void setEstimatedWalkingTimeSeconds(int estimatedWalkingTimeSeconds) {
        this.estimatedWalkingTimeSeconds = estimatedWalkingTimeSeconds;
    }

    public int getTimeSavedSeconds() { return timeSavedSeconds; }
    public void setTimeSavedSeconds(int timeSavedSeconds) { this.timeSavedSeconds = timeSavedSeconds; }

    public double getAverageSafetyScore() { return averageSafetyScore; }
    public void setAverageSafetyScore(double averageSafetyScore) {
        this.averageSafetyScore = averageSafetyScore;
    }

    public double getAverageAccessibilityScore() { return averageAccessibilityScore; }
    public void setAverageAccessibilityScore(double averageAccessibilityScore) {
        this.averageAccessibilityScore = averageAccessibilityScore;
    }

    public String getOptimizationMode() { return optimizationMode; }
    public void setOptimizationMode(String optimizationMode) { this.optimizationMode = optimizationMode; }

    public int getNodeCount() { return nodeCount; }
    public void setNodeCount(int nodeCount) { this.nodeCount = nodeCount; }

    public static class NodeStep {
        private String id;
        private String name;
        private double latitude;
        private double longitude;
        private double distanceToNextMeters;

        public NodeStep() {}

        public NodeStep(String id, String name, double latitude, double longitude,
                        double distanceToNextMeters) {
            this.id = id;
            this.name = name;
            this.latitude = latitude;
            this.longitude = longitude;
            this.distanceToNextMeters = distanceToNextMeters;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getLatitude() { return latitude; }
        public void setLatitude(double latitude) { this.latitude = latitude; }
        public double getLongitude() { return longitude; }
        public void setLongitude(double longitude) { this.longitude = longitude; }
        public double getDistanceToNextMeters() { return distanceToNextMeters; }
        public void setDistanceToNextMeters(double d) { this.distanceToNextMeters = d; }
    }
}
