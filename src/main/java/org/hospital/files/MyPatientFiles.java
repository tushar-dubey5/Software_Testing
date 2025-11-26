package org.hospital.files;
import org.hospital.domain.Patient;
import java.io.*;
public class MyPatientFiles extends Files {
    public static void readPatients() {
        try {
            File file = new File(path + "/patients.txt");
            if (!file.exists() || file.length() == 0) {
                return;
            }
            FileInputStream fileIn = new FileInputStream(file);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            while (fileIn.available() > 0) {
                Patient patient = (Patient) in.readObject();
                patients.add(patient);
                if (patient.getID() >= Patient.getStaticID()) {
                    Patient.setStaticID(patient.getID() + 1);
                }
            }
            in.close();
            fileIn.close();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading patients: " + e.getMessage());
        }
    }
    public static String writePatients(boolean added) {
        try {
            FileOutputStream fileOut = new FileOutputStream(path + "/patients.txt");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            for (Patient patient : patients) {
                out.writeObject(patient);
            }
            out.close();
            fileOut.close();
            return added ? "Patient added to system." : "Patient was removed from the system.";
        } catch (IOException e) {
            return "Error writing patients: " + e.getMessage();
        }
    }
    public static Patient getPatient(int ID) {
        for (Patient patient : patients) {
            if (patient.getID() == ID) {
                return patient;
            }
        }
        return null;
    }
    public static boolean checkForContactNumber(String contactNumber) {
        for (Patient patient : patients) {
            if (patient.getContactNumber().equals(contactNumber)) {
                return true;
            }
        }
        return false;
    }
    public static Patient[] getPatientsByAgeRange(int minAge, int maxAge) {
        java.util.ArrayList<Patient> result = new java.util.ArrayList<>();
        for (Patient patient : patients) {
            int age = patient.getAge();
            if (age >= minAge && age <= maxAge) {
                result.add(patient);  
            }
        }
        return result.toArray(new Patient[0]);
    }
    public static Patient[] getPatientsByBloodGroup(String bloodGroup) {
        java.util.ArrayList<Patient> result = new java.util.ArrayList<>();
        for (Patient patient : patients) {
            if (patient.getBloodGroup().equalsIgnoreCase(bloodGroup)) {
                result.add(patient);
            }
        }
        return result.toArray(new Patient[0]);
    }
    public static void showPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        for (Patient patient : patients) {
            System.out.println(patient.toString());
        }
    }
    public static int getPatientCount() {
        return patients.size();
    }
}
