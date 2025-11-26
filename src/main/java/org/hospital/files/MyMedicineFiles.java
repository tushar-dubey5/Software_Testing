package org.hospital.files;
import org.hospital.domain.Medicine;
import org.hospital.utils.DateHelper;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
public class MyMedicineFiles extends Files {
    public static void readMedicines() {
        try {
            File file = new File(path + "/medicines.txt");
            if (!file.exists() || file.length() == 0) {
                return;
            }
            FileInputStream fileIn = new FileInputStream(file);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            while (fileIn.available() > 0) {
                Medicine medicine = (Medicine) in.readObject();
                medicines.add(medicine);
                if (medicine.getID() >= Medicine.getStaticID()) {
                    Medicine.setStaticID(medicine.getID() + 1);
                }
            }
            in.close();
            fileIn.close();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading medicines: " + e.getMessage());
        }
    }
    public static String writeMedicines(boolean added) {
        try {
            FileOutputStream fileOut = new FileOutputStream(path + "/medicines.txt");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            for (Medicine medicine : medicines) {
                out.writeObject(medicine);
            }
            out.close();
            fileOut.close();
            return added ? "Medicine added to system." : "Medicine was removed from the system.";
        } catch (IOException e) {
            return "Error writing medicines: " + e.getMessage();
        }
    }
    public static Medicine getMedicine(int ID) {
        for (Medicine medicine : medicines) {
            if (medicine.getID() == ID) {
                return medicine;
            }
        }
        return null;
    }
    public static Medicine getMedicineByName(String name) {
        for (Medicine medicine : medicines) {
            if (medicine.getName().equalsIgnoreCase(name)) {
                return medicine;
            }
        }
        return null;
    }
    public static Medicine[] getLowStockMedicines(int threshold) {
        ArrayList<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (medicine.isLowStock(threshold)) {
                result.add(medicine);  
            }
        }
        return result.toArray(new Medicine[0]);
    }
    public static Medicine[] getExpiredMedicines() {
        ArrayList<Medicine> result = new ArrayList<>();
        for (Medicine medicine : medicines) {
            if (medicine.isExpired()) {
                result.add(medicine);
            }
        }
        return result.toArray(new Medicine[0]);
    }
    public static Medicine[] getMedicinesExpiringSoon(int days) {
        ArrayList<Medicine> result = new ArrayList<>();
        Date today = DateHelper.today();
        Date futureDate = DateHelper.addDays(today, days);
        for (Medicine medicine : medicines) {
            Date expiryDate = medicine.getExpiryDate();
            if (DateHelper.isAfter(expiryDate, today) && 
                DateHelper.isBefore(expiryDate, futureDate)) {
                result.add(medicine);
            }
        }
        return result.toArray(new Medicine[0]);
    }
    public static int updateStockBulk(int[] medicineIDs, int[] quantities) {
        int updated = 0;
        for (int i = 0; i < medicineIDs.length && i < quantities.length; i++) {
            Medicine medicine = getMedicine(medicineIDs[i]);
            if (medicine != null) {
                medicine.addStock(quantities[i]);
                updated++;
            }
        }
        if (updated > 0) {
            writeMedicines(false);
        }
        return updated;
    }
    public static boolean checkForMedicine(String name) {
        for (Medicine medicine : medicines) {
            if (medicine.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
    public static void showMedicines() {
        if (medicines.isEmpty()) {
            System.out.println("No medicines found.");
            return;
        }
        for (Medicine medicine : medicines) {
            System.out.println(medicine.toString());
        }
    }
    public static void showMedicinesWithStatus(int lowStockThreshold) {
        if (medicines.isEmpty()) {
            System.out.println("No medicines found.");
            return;
        }
        for (Medicine medicine : medicines) {
            String status = "";
            if (medicine.isExpired()) {
                status = " [EXPIRED]";
            } else if (medicine.isLowStock(lowStockThreshold)) {
                status = " [LOW STOCK]";
            }
            System.out.println(medicine.toString() + status);
        }
    }
    public static int getMedicineCount() {
        return medicines.size();
    }
    public static double calculateTotalInventoryValue() {
        double totalValue = 0.0;
        for (Medicine medicine : medicines) {
            totalValue += medicine.getStockQuantity() * medicine.getPricePerUnit();
        }
        return totalValue;
    }
}
