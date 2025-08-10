package com.fitness.model;

public class Plan {
    private String programType;
    private int age;
    private double weight;
    private Object height;
    private String fitnessLevel;
    private String dietaryPreferences;

    // Getters and Setters
    public String getProgramType() { return programType; }
    public void setProgramType(String programType) { this.programType = programType; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public Object getHeight() { return height; }
    public void setHeight(Object height) { this.height = height; }
    public String getFitnessLevel() { return fitnessLevel; }
    public void setFitnessLevel(String fitnessLevel) { this.fitnessLevel = fitnessLevel; }
    public String getDietaryPreferences() { return dietaryPreferences; }
    public void setDietaryPreferences(String dietaryPreferences) { this.dietaryPreferences = dietaryPreferences; }
}