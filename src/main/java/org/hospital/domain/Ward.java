package org.hospital.domain;

import java.io.Serializable;

public class Ward implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private String name;
    private String type;
    private int totalBeds;
    private int occupiedBeds;
    
    public Ward(String name, String type, int totalBeds) {
        this.id = staticID++;
        this.name = name;
        this.type = type;
        this.totalBeds = totalBeds;
        this.occupiedBeds = 0;
    }
    
    public int getID() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getTotalBeds() { return totalBeds; }
    public int getOccupiedBeds() { return occupiedBeds; }
    
    public int getAvailableBeds() { 
        return totalBeds - occupiedBeds; 
    }
    
    public boolean allocateBed() {
        if (occupiedBeds < totalBeds) {
            occupiedBeds++;
            return true;
        }
        return false;
    }
    
    public boolean releaseBed() {
        if (occupiedBeds > 0) {
            occupiedBeds--;
            return true;
        }
        return false;
    }
    
    public boolean isFull() { 
        return occupiedBeds >= totalBeds; 
    }
    
    public boolean isEmpty() { 
        return occupiedBeds == 0; 
    }
    
    public double getOccupancyRate() {
        if (totalBeds == 0) return 0.0;
        return (double) occupiedBeds / totalBeds * 100.0;
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        return "Ward: " + name + " (" + type + ") - " + 
               occupiedBeds + "/" + totalBeds + " beds occupied";
    }
}

