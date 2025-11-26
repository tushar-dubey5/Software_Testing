package org.hospital.domain;

import java.io.Serializable;

public class Staff extends Person implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String role;
    private String department;
    private String shift;
    private double salary;
    
    public Staff(String name, String contactNumber, String role, 
                String department, String shift, double salary) {
        super(name, contactNumber);
        this.role = role;
        this.department = department;
        this.shift = shift;
        this.salary = salary;
    }
    
    public String getRole() { return role; }
    public String getDepartment() { return department; }
    public String getShift() { return shift; }
    public double getSalary() { return salary; }
    
    public void updateShift(String newShift) { 
        this.shift = newShift; 
    }
    
    public void updateSalary(double newSalary) {
        if (newSalary > 0) {
            this.salary = newSalary;
        }
    }
    
    public boolean isNurse() { 
        return role.equalsIgnoreCase("Nurse"); 
    }
    
    public boolean isTechnician() { 
        return role.equalsIgnoreCase("Technician"); 
    }
    
    public boolean isAdmin() { 
        return role.equalsIgnoreCase("Admin"); 
    }
    
    @Override
    public String save() {
        return "Staff " + getName() + " saved successfully";
    }
    
    @Override
    public String remove() {
        return "Staff " + getName() + " removed successfully";
    }
    
    @Override
    public String toString() {
        return role + " " + getName() + " - " + department + 
               " (" + shift + " shift)";
    }
}

