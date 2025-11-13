package com.example.kuyatechfix;

public class Technician {
    private String name;
    private String skill;
    private String phone;
    private String imageUri; // <-- important!

    // Empty constructor (needed for Firebase)
    public Technician() {
    }

    // Full constructor
    public Technician(String name, String skill, String phone, String imageUri) {
        this.name = name;
        this.skill = skill;
        this.phone = phone;
        this.imageUri = imageUri;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getSkill() {
        return skill;
    }

    public String getPhone() {
        return phone;
    }

    public String getImageUri() {
        return imageUri;
    }

    // Setters (optional but useful for Firebase)
    public void setName(String name) {
        this.name = name;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
