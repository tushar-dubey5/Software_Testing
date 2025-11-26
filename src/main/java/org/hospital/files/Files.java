package org.hospital.files;
import org.hospital.domain.*;
import java.io.File;
import java.util.ArrayList;
public abstract class Files {
    protected static final String path = System.getProperty("user.dir") + "/HospitalFiles";
    protected static ArrayList<Patient> patients = new ArrayList<>();
    protected static ArrayList<Doctor> doctors = new ArrayList<>();
    protected static ArrayList<Appointment> appointments = new ArrayList<>();
    protected static ArrayList<Medicine> medicines = new ArrayList<>();
    public static void clearAll() {
        patients.clear();
        doctors.clear();
        appointments.clear();
        medicines.clear();
    }
    public static void readFiles() {
        new File(path).mkdir();
        clearAll();
        MyPatientFiles.readPatients();
        MyDoctorFiles.readDoctors();
        MyMedicineFiles.readMedicines();
        MyAppointmentFiles.readAppointments();
    }
    public static String save(Patient patient) {
        patients.add(patient);
        return MyPatientFiles.writePatients(true);
    }
    public static String remove(Patient patient) {
        ArrayList<Appointment> toRemoveApt = new ArrayList<>();
        for (Appointment apt : appointments) {
            if (apt.getPatient().equals(patient)) {
                toRemoveApt.add(apt);
            }
        }
        for (Appointment apt : toRemoveApt) {
            apt.remove();
        }
        patients.remove(patient);
        return MyPatientFiles.writePatients(false);
    }
    public static String save(Doctor doctor) {
        doctors.add(doctor);
        return MyDoctorFiles.writeDoctors(true);
    }
    public static String remove(Doctor doctor) {
        ArrayList<Appointment> toRemoveApt = new ArrayList<>();
        for (Appointment apt : appointments) {
            if (apt.getDoctor().equals(doctor)) {
                toRemoveApt.add(apt);
            }
        }
        for (Appointment apt : toRemoveApt) {
            apt.remove();
        }
        doctors.remove(doctor);
        return MyDoctorFiles.writeDoctors(false);
    }
    public static String save(Appointment appointment) {
        boolean found = false;
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getID() == appointment.getID()) {
                appointments.set(i, appointment);  
                found = true;
                break;
            }
        }
        if (!found) {
            appointments.add(appointment);
        }
        return MyAppointmentFiles.writeAppointments(true);
    }
    public static String remove(Appointment appointment) {
        appointments.remove(appointment);
        return MyAppointmentFiles.writeAppointments(false);
    }
    public static String save(Medicine medicine) {
        boolean found = false;
        for (int i = 0; i < medicines.size(); i++) {
            if (medicines.get(i).getID() == medicine.getID()) {
                medicines.set(i, medicine);  
                found = true;
                break;
            }
        }
        if (!found) {
            medicines.add(medicine);
        }
        return MyMedicineFiles.writeMedicines(true);
    }
    public static String remove(Medicine medicine) {
        medicines.remove(medicine);
        return MyMedicineFiles.writeMedicines(false);
    }
}
