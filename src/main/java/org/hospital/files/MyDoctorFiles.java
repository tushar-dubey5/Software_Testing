package org.hospital.files;
import org.hospital.domain.Doctor;
import java.io.*;
public class MyDoctorFiles extends Files {
    public static void readDoctors() {
        try {
            File file = new File(path + "/doctors.txt");
            if (!file.exists() || file.length() == 0) {
                return;
            }
            FileInputStream fileIn = new FileInputStream(file);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            while (fileIn.available() > 0) {
                Doctor doctor = (Doctor) in.readObject();
                doctors.add(doctor);
                if (doctor.getID() >= Doctor.getStaticID()) {
                    Doctor.setStaticID(doctor.getID() + 1);
                }
            }
            in.close();
            fileIn.close();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading doctors: " + e.getMessage());
        }
    }
    public static String writeDoctors(boolean added) {
        try {
            FileOutputStream fileOut = new FileOutputStream(path + "/doctors.txt");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            for (Doctor doctor : doctors) {
                out.writeObject(doctor);
            }
            out.close();
            fileOut.close();
            return added ? "Doctor added to system." : "Doctor was removed from the system.";
        } catch (IOException e) {
            return "Error writing doctors: " + e.getMessage();
        }
    }
    public static Doctor getDoctor(int ID) {
        for (Doctor doctor : doctors) {
            if (doctor.getID() == ID) {
                return doctor;
            }
        }
        return null;
    }
    public static Doctor[] getDoctorsBySpecialization(String specialization) {
        java.util.ArrayList<Doctor> result = new java.util.ArrayList<>();
        for (Doctor doctor : doctors) {
            if (doctor.getSpecialization().equalsIgnoreCase(specialization)) {
                result.add(doctor);  
            }
        }
        return result.toArray(new Doctor[0]);
    }
    public static Doctor[] getDoctorsByExperience(int minExperience) {
        java.util.ArrayList<Doctor> result = new java.util.ArrayList<>();
        for (Doctor doctor : doctors) {
            if (doctor.getExperienceYears() >= minExperience) {
                result.add(doctor);
            }
        }
        return result.toArray(new Doctor[0]);
    }
    public static boolean checkForContactNumber(String contactNumber) {
        for (Doctor doctor : doctors) {
            if (doctor.getContactNumber().equals(contactNumber)) {
                return true;
            }
        }
        return false;
    }
    public static void showDoctors() {
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        for (Doctor doctor : doctors) {
            System.out.println(doctor.toString());
        }
    }
    public static void showDoctorsBySpecialization() {
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        java.util.Set<String> specializations = new java.util.HashSet<>();
        for (Doctor doctor : doctors) {
            specializations.add(doctor.getSpecialization());
        }
        for (String spec : specializations) {
            System.out.println("\n" + spec + ":");
            for (Doctor doctor : doctors) {
                if (doctor.getSpecialization().equals(spec)) {
                    System.out.println("  " + doctor.toString());
                }
            }
        }
    }
    public static int getDoctorCount() {
        return doctors.size();
    }
}
