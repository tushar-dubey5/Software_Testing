package org.hospital.domain;

import java.io.Serializable;

public class Bed implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private String bedNumber;
    private int wardID;
    private boolean isOccupied;
    private Integer patientID;
    
    public Bed(String bedNumber, int wardID) {
        this.id = staticID++;
        this.bedNumber = bedNumber;
        this.wardID = wardID;
        this.isOccupied = false;
        this.patientID = null;
    }
    
    public int getID() { return id; }
    public String getBedNumber() { return bedNumber; }
    public int getWardID() { return wardID; }
    public boolean isOccupied() { return isOccupied; }
    public Integer getPatientID() { return patientID; }
    
    public boolean assignPatient(int patientID) {
        if (!isOccupied) {
            this.patientID = patientID;
            this.isOccupied = true;
            return true;
        }
        return false;
    }
    
    public boolean releasePatient() {
        if (isOccupied) {
            this.patientID = null;
            this.isOccupied = false;
            return true;
        }
        return false;
    }
    
    public boolean isAvailable() { 
        return !isOccupied; 
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        String status = isOccupied ? "Occupied (Patient ID: " + patientID + ")" : "Available";
        return "Bed " + bedNumber + " - " + status;
    }
}

