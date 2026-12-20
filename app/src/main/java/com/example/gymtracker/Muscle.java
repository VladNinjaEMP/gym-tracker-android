package com.example.gymtracker;

public class Muscle {
    private int muscleId;
    private String name;
    private String position;
    private byte[] imageMale;
    private byte[] imageFemale;

    public Muscle() {}

    public int getMuscleId() { return muscleId; }
    public void setMuscleId(int muscleId) { this.muscleId = muscleId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public byte[] getImageMale() { return imageMale; }
    public void setImageMale(byte[] imageMale) { this.imageMale = imageMale; }

    public byte[] getImageFemale() { return imageFemale; }
    public void setImageFemale(byte[] imageFemale) { this.imageFemale = imageFemale; }
}