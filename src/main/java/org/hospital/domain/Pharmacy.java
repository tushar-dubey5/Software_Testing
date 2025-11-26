package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class Pharmacy implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private int prescriptionID;
    private int medicineID;
    private int quantityDispensed;
    private Date dispensedDate;
    private double cost;
    private boolean isDispensed;
    
    public Pharmacy(int prescriptionID, int medicineID, int quantityDispensed, 
                   Date dispensedDate, double cost) {
        this.id = staticID++;
        this.prescriptionID = prescriptionID;
        this.medicineID = medicineID;
        this.quantityDispensed = quantityDispensed;
        this.dispensedDate = dispensedDate;
        this.cost = cost;
        this.isDispensed = false;
    }
    
    public int getID() { return id; }
    public int getPrescriptionID() { return prescriptionID; }
    public int getMedicineID() { return medicineID; }
    public int getQuantityDispensed() { return quantityDispensed; }
    public Date getDispensedDate() { return dispensedDate; }
    public double getCost() { return cost; }
    public boolean isDispensed() { return isDispensed; }
    
    public void markAsDispensed() { 
        this.isDispensed = true; 
    }
    
    public void dispensePrescription() { 
        this.isDispensed = true; 
    }
    
    public boolean isPending() { 
        return !isDispensed; 
    }
    
    public void updateQuantity(int newQuantity) {
        if (!isDispensed && newQuantity > 0) {
            this.quantityDispensed = newQuantity;
        }
    }
    
    public void updateCost(double newCost) {
        if (!isDispensed && newCost >= 0) {
            this.cost = newCost;
        }
    }
    
    public double getTotalCost() { 
        return cost * quantityDispensed; 
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        String status = isDispensed ? "Dispensed" : "Pending";
        return "Pharmacy Record #" + id + " - Prescription: " + prescriptionID + 
               ", Quantity: " + quantityDispensed + " (" + status + ")";
    }
}

