package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private int patientID;
    private int doctorID;
    private Date recordDate;
    private String diagnosis;
    private String treatment;
    private String notes;
    
    public MedicalRecord(int patientID, int doctorID, Date recordDate, 
                        String diagnosis, String treatment) {
        this.id = staticID++;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.recordDate = recordDate;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = "";
    }
    
    public int getID() { return id; }
    public int getPatientID() { return patientID; }
    public int getDoctorID() { return doctorID; }
    public Date getRecordDate() { return recordDate; }
    public String getDiagnosis() { return diagnosis; }
    public String getTreatment() { return treatment; }
    public String getNotes() { return notes; }
    
    public void setNotes(String notes) { 
        this.notes = notes; 
    }
    
    public void updateDiagnosis(String newDiagnosis) { 
        this.diagnosis = newDiagnosis; 
    }
    
    public void updateTreatment(String treatment) { 
        this.treatment = treatment; 
    }
    
    public void addNotes(String additionalNotes) {
        if (this.notes.isEmpty()) {
            this.notes = additionalNotes;
        } else {
            this.notes = this.notes + "; " + additionalNotes;
        }
    }
    
    public boolean hasNotes() {
        return notes != null && !notes.trim().isEmpty();
    }
    
    public String getSummary() {
        return "Diagnosis: " + diagnosis + ", Treatment: " + treatment;
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        return "Medical Record #" + id + " - Patient: " + patientID + 
               ", Diagnosis: " + diagnosis;
    }
}

