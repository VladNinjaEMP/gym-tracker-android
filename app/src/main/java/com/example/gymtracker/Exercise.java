package com.example.gymtracker;

public class Exercise {
    private int exerciseId;
    private String name;
    private String description;
    private String nutritionAdvice;
    private byte[] image;

    public Exercise() {}

    public int getExerciseId() { return exerciseId; }
    public void setExerciseId(int exerciseId) { this.exerciseId = exerciseId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNutritionAdvice() { return nutritionAdvice; }
    public void setNutritionAdvice(String nutritionAdvice) { this.nutritionAdvice = nutritionAdvice; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }
}