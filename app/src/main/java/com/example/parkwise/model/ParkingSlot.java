package com.example.parkwise.model;

public class ParkingSlot {

    private long id;
    private String name;
    private String location;
    private double pricePerHour;
    private boolean isFavorite;

    // Constructor
    public ParkingSlot(long id, String name, String location, double pricePerHour, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.pricePerHour = pricePerHour;
        this.isFavorite = isFavorite;
    }

    // Getters
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public double getPricePerHour() {
        return pricePerHour;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    // Setter for favorite status (we will need this later)
    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
}