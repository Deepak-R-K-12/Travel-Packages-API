
package com.example.travel_packages.model;

public class TravelPackage {

    private Long id;
    private String name;
    private String destination;
    private String category;
    private double pricePerPerson;
    private int durationDays;
    private boolean includesFlight;

    public TravelPackage() {}

    public TravelPackage(Long id, String name, String destination,
            String category, double pricePerPerson,
            int durationDays, boolean includesFlight) {
        this.id = id;
        this.name = name;
        this.destination = destination;
        this.category = category;
        this.pricePerPerson = pricePerPerson;
        this.durationDays = durationDays;
        this.includesFlight = includesFlight;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
    }

    public double getPricePerPerson() { return pricePerPerson; }
    public void setPricePerPerson(double pricePerPerson) {
        this.pricePerPerson = pricePerPerson;
    }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public boolean isIncludesFlight() { return includesFlight; }
    public void setIncludesFlight(boolean includesFlight) {
        this.includesFlight = includesFlight;
    }
}
