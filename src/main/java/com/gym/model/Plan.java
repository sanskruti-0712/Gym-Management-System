package com.gym.model;

public class Plan {
    private int id;
    private String name;
    private int durationMonths;
    private double price;
    private String description;

    public Plan() {}

    public Plan(int id, String name, int durationMonths, double price, String description) {
        this.id = id;
        this.name = name;
        this.durationMonths = durationMonths;
        this.price = price;
        this.description = description;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getName()                 { return name; }
    public void setName(String n)           { this.name = n; }

    public int getDurationMonths()          { return durationMonths; }
    public void setDurationMonths(int d)    { this.durationMonths = d; }

    public double getPrice()                { return price; }
    public void setPrice(double p)          { this.price = p; }

    public String getDescription()          { return description; }
    public void setDescription(String d)    { this.description = d; }

    @Override
    public String toString() { return name + " (" + durationMonths + " mo) - ₹" + price; }
}
