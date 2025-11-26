package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class Bill implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private int patientID;
    private Date billDate;
    private double consultationFee;
    private double medicationCost;
    private double roomCharges;
    private double totalAmount;
    private boolean isPaid;
    
    public Bill(int patientID, Date billDate, double consultationFee, 
                double medicationCost, double roomCharges) {
        this.id = staticID++;
        this.patientID = patientID;
        this.billDate = billDate;
        this.consultationFee = consultationFee;
        this.medicationCost = medicationCost;
        this.roomCharges = roomCharges;
        this.totalAmount = consultationFee + medicationCost + roomCharges;
        this.isPaid = false;
    }
    
    public int getID() { return id; }
    public int getPatientID() { return patientID; }
    public Date getBillDate() { return billDate; }
    public double getConsultationFee() { return consultationFee; }
    public double getMedicationCost() { return medicationCost; }
    public double getRoomCharges() { return roomCharges; }
    public double getTotalAmount() { return totalAmount; }
    public boolean isPaid() { return isPaid; }
    
    public void markAsPaid() { 
        this.isPaid = true; 
    }
    
    public boolean isPending() { 
        return !isPaid; 
    }
    
    public void addConsultationFee(double additionalFee) {
        this.consultationFee += additionalFee;
        recalculateTotal();
    }
    
    public void addMedicationCost(double cost) {
        this.medicationCost += cost;
        recalculateTotal();
    }
    
    public void addRoomCharges(double charges) {
        this.roomCharges += charges;
        recalculateTotal();
    }
    
    private void recalculateTotal() {
        this.totalAmount = consultationFee + medicationCost + roomCharges;
    }
    
    public double getOutstandingAmount() { 
        return isPaid ? 0.0 : totalAmount; 
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        String status = isPaid ? "Paid" : "Pending";
        return "Bill #" + id + " - Patient: " + patientID + 
               ", Total: $" + String.format("%.2f", totalAmount) + " (" + status + ")";
    }
}

