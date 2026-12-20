package com.example.gymtracker;

public class User {
    private int userId;
    private String username;
    private String password;
    private double bodyWeight;
    private double height;
    private int birthYear;
    private String gender;
    private int targetMuscleId;
    private byte[] profileImage;

    public User() {
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public double getBodyWeight() { return bodyWeight; }
    public void setBodyWeight(double bodyWeight) { this.bodyWeight = bodyWeight; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    public int getBirthYear() { return birthYear; }
    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getTargetMuscleId() { return targetMuscleId; }
    public void setTargetMuscleId(int targetMuscleId) { this.targetMuscleId = targetMuscleId; }

    public byte[] getProfileImage() { return profileImage; }
    public void setProfileImage(byte[] profileImage) { this.profileImage = profileImage; }
}