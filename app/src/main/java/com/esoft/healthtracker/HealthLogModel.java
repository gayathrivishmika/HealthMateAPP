package com.esoft.healthtracker;

public class HealthLogModel {
    String date;
    int steps, calories, water;
    double weight;

    public HealthLogModel(String date, int steps, int calories, int water, double weight) {
        this.date = date;
        this.steps = steps;
        this.calories = calories;
        this.water = water;
        this.weight = weight;
    }

    public String getDate() { return date; }
    public int getSteps() { return steps; }
    public int getCalories() { return calories; }
    public int getWater() { return water; }
    public double getWeight() { return weight; }
}