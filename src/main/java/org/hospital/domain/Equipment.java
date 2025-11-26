package org.hospital.domain;

import java.io.Serializable;
import java.util.Date;

public class Equipment implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int staticID = 1;
    
    private int id;
    private String name;
    private String type;
    private String status;
    private Date lastMaintenanceDate;
    private int wardID;
    
    public Equipment(String name, String type, int wardID) {
        this.id = staticID++;
        this.name = name;
        this.type = type;
        this.status = "Available";
        this.lastMaintenanceDate = new Date();
        this.wardID = wardID;
    }
    
    public int getID() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public Date getLastMaintenanceDate() { return lastMaintenanceDate; }
    public int getWardID() { return wardID; }
    
    public void markInUse() { 
        this.status = "In Use"; 
    }
    
    public void markAvailable() { 
        this.status = "Available"; 
    }
    
    public void markUnderMaintenance() { 
        this.status = "Under Maintenance"; 
    }
    
    public boolean isAvailable() { 
        return status.equals("Available"); 
    }
    
    public boolean isInUse() { 
        return status.equals("In Use"); 
    }
    
    public boolean isUnderMaintenance() { 
        return status.equals("Under Maintenance"); 
    }
    
    public void performMaintenance() {
        this.lastMaintenanceDate = new Date();
        this.status = "Available";
    }
    
    public static int getStaticID() { return staticID; }
    public static void setStaticID(int id) { staticID = id; }
    
    @Override
    public String toString() {
        return type + " - " + name + " (" + status + ")";
    }
}

