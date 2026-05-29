package com.tumbuhkembang.domain.model;

public class Measurement {
    private final long id;
    private final long childId;
    private final String date;
    private final double weight;
    private final double height;
    private final double headCirc;
    private final String notes;
    private final long createdAt;

    public Measurement(long id, long childId, String date, double weight, double height, 
                       double headCirc, String notes, long createdAt) {
        this.id = id;
        this.childId = childId;
        this.date = date;
        this.weight = weight;
        this.height = height;
        this.headCirc = headCirc;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public long getChildId() { return childId; }
    public String getDate() { return date; }
    public double getWeight() { return weight; }
    public double getHeight() { return height; }
    public double getHeadCirc() { return headCirc; }
    public String getNotes() { return notes; }
    public long getCreatedAt() { return createdAt; }
}
