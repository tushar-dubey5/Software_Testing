package org.hospital.domain;

import org.hospital.files.Files;

public class Patient extends Person {
    private static int staticID = 1;
    
    private final int age;
    private final String bloodGroup;
    private String medicalHistory;

    public Patient(String name, String contactNumber, int age, String bloodGroup) {
        super(name, contactNumber);
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.medicalHistory = "";
        this.ID = staticID;
        staticID++;
    }

    public int getAge() {
        return age;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public static int getStaticID() {
        return staticID;
    }

    public static void setStaticID(int staticID) {
        Patient.staticID = staticID;
    }

    @Override
    public String save() {
        return Files.save(this);
    }

    @Override
    public String remove() {
        if (this.ID == staticID - 1) staticID--;
        return Files.remove(this);
    }

    @Override
    public String toString() {
        return String.format("%d. %s, Age: %d, Blood Group: %s, Contact: %s", 
                           ID, name, age, bloodGroup, contactNumber);
    }
}


