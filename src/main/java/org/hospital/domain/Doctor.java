package org.hospital.domain;

import org.hospital.files.Files;

public class Doctor extends Person {
    private static int staticID = 1;
    
    private final String specialization;
    private final int experienceYears;

    public Doctor(String name, String contactNumber, String specialization, int experienceYears) {
        super(name, contactNumber);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.ID = staticID;
        staticID++;
    }

    public String getSpecialization() {
        return specialization;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public static int getStaticID() {
        return staticID;
    }

    public static void setStaticID(int staticID) {
        Doctor.staticID = staticID;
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
        return String.format("%d. Dr. %s, %s, %d years exp, Contact: %s", 
                           ID, name, specialization, experienceYears, contactNumber);
    }
}


