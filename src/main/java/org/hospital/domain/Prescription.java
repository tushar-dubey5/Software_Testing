package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private int patientID;
    private int doctorID;
    private int medicineID;
    private Date prescriptionDate;
    private String dosage;
    private int duration;
    private boolean isFilled;
    
    public Prescription(int patientID, int doctorID, int medicineID, 
                       Date prescriptionDate, String dosage, int duration) {
        this.id = staticID++;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.medicineID = medicineID;
        this.prescriptionDate = prescriptionDate;
        this.dosage = dosage;
        this.duration = duration;
        this.isFilled = false;
    }
    
    public int getID() { return id; }
    public int getPatientID() { return patientID; }
    public int getDoctorID() { return doctorID; }
    public int getMedicineID() { return medicineID; }
    public Date getPrescriptionDate() { return prescriptionDate; }
    public String getDosage() { return dosage; }
    public int getDuration() { return duration; }
    public boolean isFilled() { return isFilled; }
    
    public void fillPrescription() { 
        this.isFilled = true; 
    }
    
    public boolean isPending() { 
        return !isFilled; 
    }
    
    public void updateDosage(String newDosage) {
        if (!isFilled) {
            this.dosage = newDosage;
        }
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        String status = isFilled ? "Filled" : "Pending";
        return "Prescription #" + id + " - Medicine: " + medicineID + 
               ", Dosage: " + dosage + " (" + status + ")";
    }
}

