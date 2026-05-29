package com.tumbuhkembang.domain.model;

public class Child {
    private final long id;
    private final long userId;
    private final String name;
    private final String birthDate;
    private final String gender;
    private final double birthWeight;
    private final double birthHeight;
    private final double birthHeadCirc;
    private final String photoPath;
    private final String doctorName;

    public Child(long id, long userId, String name, String birthDate, String gender, 
                 double birthWeight, double birthHeight, double birthHeadCirc, 
                 String photoPath, String doctorName) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.birthDate = birthDate;
        this.gender = gender;
        this.birthWeight = birthWeight;
        this.birthHeight = birthHeight;
        this.birthHeadCirc = birthHeadCirc;
        this.photoPath = photoPath;
        this.doctorName = doctorName;
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public String getName() { return name; }
    public String getBirthDate() { return birthDate; }
    public String getGender() { return gender; }
    public double getBirthWeight() { return birthWeight; }
    public double getBirthHeight() { return birthHeight; }
    public double getBirthHeadCirc() { return birthHeadCirc; }
    public String getPhotoPath() { return photoPath; }
    public String getDoctorName() { return doctorName; }
}
