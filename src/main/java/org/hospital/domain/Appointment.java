package org.hospital.domain;

import org.hospital.files.Files;
import org.hospital.utils.DateHelper;
import java.io.Serializable;
import java.util.Date;

public class Appointment implements Serializable {
    private static int staticID = 1;
    
    private final int ID;
    private final Patient patient;
    private final Doctor doctor;
    private final Date appointmentDate;
    private final String timeSlot;
    private String status;

    public Appointment(Patient patient, Doctor doctor, Date appointmentDate, String timeSlot) {
        this.ID = staticID;
        staticID++;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.timeSlot = timeSlot;
        this.status = "SCHEDULED";
    }

    public int getID() {
        return ID;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getStatus() {
        return status;
    }

    public void complete() {
        this.status = "COMPLETED";
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    public static int getStaticID() {
        return staticID;
    }

    public static void setStaticID(int staticID) {
        Appointment.staticID = staticID;
    }

    public String save() {
        return Files.save(this);
    }

    public String remove() {
        if (this.ID == staticID - 1) staticID--;
        return Files.remove(this);
    }

    @Override
    public String toString() {
        return String.format("Appointment #%d: %s with Dr. %s on %s at %s [%s]",
                           ID, patient.getName(), doctor.getName(), 
                           DateHelper.formatDate(appointmentDate), timeSlot, status);
    }
}


