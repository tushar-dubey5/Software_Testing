package org.hospital.files;
import org.hospital.domain.Appointment;
import org.hospital.domain.Doctor;
import org.hospital.domain.Patient;
import org.hospital.utils.DateHelper;
import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
public class MyAppointmentFiles extends Files {
    public static void readAppointments() {
        try {
            File file = new File(path + "/appointments.txt");
            if (!file.exists() || file.length() == 0) {
                return;
            }
            FileInputStream fileIn = new FileInputStream(file);
            ObjectInputStream in = new ObjectInputStream(fileIn);
            while (fileIn.available() > 0) {
                Appointment appointment = (Appointment) in.readObject();
                appointments.add(appointment);
                if (appointment.getID() >= Appointment.getStaticID()) {
                    Appointment.setStaticID(appointment.getID() + 1);
                }
            }
            in.close();
            fileIn.close();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading appointments: " + e.getMessage());
        }
    }
    public static String writeAppointments(boolean added) {
        try {
            FileOutputStream fileOut = new FileOutputStream(path + "/appointments.txt");
            ObjectOutputStream out = new ObjectOutputStream(fileOut);
            for (Appointment appointment : appointments) {
                out.writeObject(appointment);
            }
            out.close();
            fileOut.close();
            return added ? "Appointment added to system." : "Appointment was removed from the system.";
        } catch (IOException e) {
            return "Error writing appointments: " + e.getMessage();
        }
    }
    public static Appointment getAppointment(int ID) {
        for (Appointment appointment : appointments) {
            if (appointment.getID() == ID) {
                return appointment;
            }
        }
        return null;
    }
    public static Appointment[] getAppointmentsByPatient(int patientID) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getID() == patientID) {
                result.add(appointment);  
            }
        }
        return result.toArray(new Appointment[0]);
    }
    public static Appointment[] getAppointmentsByDoctor(int doctorID) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getDoctor().getID() == doctorID) {
                result.add(appointment);
            }
        }
        return result.toArray(new Appointment[0]);
    }
    public static Appointment[] getAppointmentsByStatus(String status) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getStatus().equalsIgnoreCase(status)) {
                result.add(appointment);
            }
        }
        return result.toArray(new Appointment[0]);
    }
    public static List<String> findAvailableSlots(Doctor doctor, Date startDate, int days) {
        List<String> availableSlots = new ArrayList<>();
        String[] timeSlots = {
            "09:00-09:30", "09:30-10:00", "10:00-10:30", "10:30-11:00",
            "11:00-11:30", "11:30-12:00", "14:00-14:30", "14:30-15:00",
            "15:00-15:30", "15:30-16:00", "16:00-16:30", "16:30-17:00"
        };
        for (int i = 0; i < days; i++) {
            Date currentDate = DateHelper.addDays(startDate, i);
            for (String timeSlot : timeSlots) {
                boolean isBooked = false;
                for (Appointment apt : appointments) {
                    if (apt.getDoctor().getID() == doctor.getID() &&
                        DateHelper.formatDate(apt.getAppointmentDate()).equals(DateHelper.formatDate(currentDate)) &&
                        apt.getTimeSlot().equals(timeSlot) &&
                        apt.getStatus().equals("SCHEDULED")) {
                        isBooked = true;
                        break;
                    }
                }
                if (!isBooked) {
                    String slotInfo = DateHelper.formatDate(currentDate) + " " + timeSlot;
                    availableSlots.add(slotInfo);  
                }
            }
        }
        return availableSlots;
    }
    public static Appointment[] getAppointmentsByDate(Date date) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (DateHelper.formatDate(appointment.getAppointmentDate()).equals(DateHelper.formatDate(date))) {
                result.add(appointment);
            }
        }
        return result.toArray(new Appointment[0]);
    }
    public static Appointment[] getUpcomingAppointments() {
        ArrayList<Appointment> result = new ArrayList<>();
        Date today = DateHelper.today();
        for (Appointment appointment : appointments) {
            if (DateHelper.isAfter(appointment.getAppointmentDate(), today) &&
                appointment.getStatus().equals("SCHEDULED")) {
                result.add(appointment);
            }
        }
        return result.toArray(new Appointment[0]);
    }
    public static void showAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment appointment : appointments) {
            System.out.println(appointment.toString());
        }
    }
    public static void showAppointmentsForPatient(int patientID) {
        boolean found = false;
        for (Appointment appointment : appointments) {
            if (appointment.getPatient().getID() == patientID) {
                System.out.println(appointment.toString());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No appointments found for this patient.");
        }
    }
    public static int getAppointmentCount() {
        return appointments.size();
    }
}
