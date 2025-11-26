package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class Lab implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private int patientID;
    private int doctorID;
    private String testName;
    private Date testDate;
    private String status;
    private String result;
    private boolean isNormal;
    
    public Lab(int patientID, int doctorID, String testName, Date testDate) {
        this.id = staticID++;
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.testName = testName;
        this.testDate = testDate;
        this.status = "Pending";
        this.result = "";
        this.isNormal = true;
    }
    
    public int getID() { return id; }
    public int getPatientID() { return patientID; }
    public int getDoctorID() { return doctorID; }
    public String getTestName() { return testName; }
    public Date getTestDate() { return testDate; }
    public String getStatus() { return status; }
    public String getResult() { return result; }
    public boolean isNormal() { return isNormal; }
    
    public void startTest() { 
        this.status = "In Progress"; 
    }
    
    public void completeTest(String result, boolean isNormal) {
        this.status = "Completed";
        this.result = result;
        this.isNormal = isNormal;
    }
    
    public void setResult(String result) { 
        this.result = result; 
    }
    
    public boolean isPending() { 
        return status.equals("Pending"); 
    }
    
    public boolean isInProgress() { 
        return status.equals("In Progress"); 
    }
    
    public boolean isCompleted() { 
        return status.equals("Completed"); 
    }
    
    public boolean hasAbnormalResult() { 
        return isCompleted() && !isNormal; 
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        return "Lab Test: " + testName + " - Patient: " + patientID + 
               " (" + status + ")";
    }
}

