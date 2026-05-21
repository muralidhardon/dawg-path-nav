package com.campusnav.model;

public class CampusNode {
    private String id;
    private String name;
    private double latitude;
    private double longitude;
    private boolean accessible;
    private String type;

    public CampusNode() {}

    public CampusNode(String id, String name, double latitude, double longitude,
                      boolean accessible, String type) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.accessible = accessible;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public boolean isAccessible() { return accessible; }
    public void setAccessible(boolean accessible) { this.accessible = accessible; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return "CampusNode{id='" + id + "', name='" + name + "'}";
    }
}
