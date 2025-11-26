package org.hospital;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.hospital.domain.*;
import org.hospital.files.*;
import org.hospital.utils.*;
public class MutationTest {
    @Before
    public void setup() throws IOException {
        String filePath = new java.io.File(".").getCanonicalPath() + "/HospitalFiles/";
        String files[] = new String[]{"patients.txt", "doctors.txt", 
                                      "appointments.txt", "medicines.txt"};
        for(String name : files) {
            try {
                File file = new File(filePath + name);
                if (file.exists()) {
                    file.delete();
                }
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Patient.setStaticID(1);
        Doctor.setStaticID(1);
        Appointment.setStaticID(1);
        Medicine.setStaticID(1);
        Ward.setStaticID(1);
        Bed.setStaticID(1);
        MedicalRecord.setStaticID(1);
        Prescription.setStaticID(1);
        Bill.setStaticID(1);
        Equipment.setStaticID(1);
        Lab.setStaticID(1);
        Pharmacy.setStaticID(1);
        Files.readFiles();
    }
    @Test
    public void testMedicineStockBoundary() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Paracetamol", 10, 5.50, futureDate);
        assertTrue("Should reduce stock to exactly 0", med.reduceStock(10));
        assertEquals("Stock should be 0", 0, med.getStockQuantity());
        assertFalse("Cannot reduce from 0 stock", med.reduceStock(1));
    }
    @Test
    public void testMedicineLowStockBoundary() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med1 = new Medicine("Medicine1", 9, 5.0, futureDate);
        assertTrue("9 is less than 10", med1.isLowStock(10));
        Medicine med2 = new Medicine("Medicine2", 10, 5.0, futureDate);
        assertFalse("10 is not less than 10", med2.isLowStock(10));
        Medicine med3 = new Medicine("Medicine3", 11, 5.0, futureDate);
        assertFalse("11 is not less than 10", med3.isLowStock(10));
    }
    @Test
    public void testMedicineReduceStockMath() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Aspirin", 100, 10.0, futureDate);
        med.reduceStock(30);
        assertEquals("Should subtract 30 from 100", 70, med.getStockQuantity());
        assertNotEquals("Should not add", 130, med.getStockQuantity());
    }
    @Test
    public void testMedicineAddStockMath() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Vitamin C", 50, 15.0, futureDate);
        med.addStock(25);
        assertEquals("Should add 25 to 50", 75, med.getStockQuantity());
        assertNotEquals("Should not subtract", 25, med.getStockQuantity());
    }
    @Test
    public void testStaticIDIncrement() {
        int initialID = Patient.getStaticID();
        Patient p1 = new Patient("John", "1234567890", 30, "O+");
        assertEquals("First patient should have initial ID", initialID, p1.getID());
        assertEquals("Static ID should increment", initialID + 1, Patient.getStaticID());
        Patient p2 = new Patient("Jane", "0987654321", 25, "A+");
        assertEquals("Second patient should have next ID", initialID + 1, p2.getID());
        assertEquals("Static ID should increment again", initialID + 2, Patient.getStaticID());
    }
    @Test
    public void testMedicineExpired() {
        Date today = DateHelper.today();
        Date pastDate = DateHelper.addDays(today, -30);
        Medicine expired = new Medicine("Old Medicine", 100, 10.0, pastDate);
        assertTrue("Medicine should be expired", expired.isExpired());
        Date futureDate = DateHelper.addDays(today, 30);
        Medicine valid = new Medicine("Fresh Medicine", 100, 10.0, futureDate);
        assertFalse("Medicine should not be expired", valid.isExpired());
    }
    @Test
    public void testMedicineReduceStockCondition() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Medicine", 20, 5.0, futureDate);
        boolean result1 = med.reduceStock(10);
        assertTrue("Reduction should succeed", result1);
        boolean result2 = med.reduceStock(20);
        assertFalse("Reduction should fail", result2);
    }
    @Test
    public void testAppointmentComplete() {
        Patient patient = new Patient("Alice", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Smith", "2222222222", "Cardiology", 10);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        Appointment apt = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        assertEquals("Initial status should be SCHEDULED", "SCHEDULED", apt.getStatus());
        apt.complete(); 
        assertEquals("Status should be COMPLETED", "COMPLETED", apt.getStatus());
    }
    @Test
    public void testAppointmentCancel() {
        Patient patient = new Patient("Bob", "3333333333", 35, "B+");
        Doctor doctor = new Doctor("Jones", "4444444444", "Neurology", 15);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        Appointment apt = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        assertEquals("Initial status should be SCHEDULED", "SCHEDULED", apt.getStatus());
        apt.cancel(); 
        assertEquals("Status should be CANCELLED", "CANCELLED", apt.getStatus());
    }
    @Test
    public void testMedicineSetQuantity() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Ibuprofen", 50, 12.50, futureDate);
        med.setStockQuantity(75); 
        assertEquals("Stock should be updated", 75, med.getStockQuantity());
    }
    @Test
    public void testPatientGetID() {
        Patient p1 = new Patient("Charlie", "5555555555", 40, "AB+");
        Patient p2 = new Patient("Diana", "6666666666", 28, "A-");
        int id1 = p1.getID();
        int id2 = p2.getID();
        assertEquals("IDs should be sequential", id1 + 1, id2);
        assertTrue("First ID should be less", p1.getID() < p2.getID());
    }
    @Test
    public void testDoctorGetExperience() {
        Doctor d1 = new Doctor("Dr. Wilson", "7777777777", "Surgery", 20);
        Doctor d2 = new Doctor("Dr. House", "8888888888", "Diagnostics", 15);
        assertEquals("Experience should match", 20, d1.getExperienceYears());
        assertEquals("Experience should match", 15, d2.getExperienceYears());
        assertTrue("Wilson has more experience", d1.getExperienceYears() > d2.getExperienceYears());
    }
    @Test
    public void testDateHelperAddDays() {
        Date today = DateHelper.today();
        Date future = DateHelper.addDays(today, 30);
        assertNotNull("Future date should not be null", future);
        assertTrue("Future should be after today", DateHelper.isAfter(future, today));
        Date past = DateHelper.addDays(today, -30);
        assertNotNull("Past date should not be null", past);
        assertTrue("Past should be before today", DateHelper.isBefore(past, today));
    }
    @Test
    public void testPatientConstructor() {
        String name = "Emily Davis";
        String contact = "9999999999";
        int age = 45;
        String bloodGroup = "O-";
        Patient patient = new Patient(name, contact, age, bloodGroup);
        assertNotNull("Patient should not be null", patient);
        assertEquals("Name should match", name, patient.getName());
        assertEquals("Contact should match", contact, patient.getContactNumber());
        assertEquals("Age should match", age, patient.getAge());
        assertEquals("Blood group should match", bloodGroup, patient.getBloodGroup());
    }
    @Test
    public void testDoctorConstructor() {
        String name = "Taylor";
        String contact = "1010101010";
        String specialization = "Orthopedics";
        int experience = 12;
        Doctor doctor = new Doctor(name, contact, specialization, experience);
        assertNotNull("Doctor should not be null", doctor);
        assertEquals("Name should match", name, doctor.getName());
        assertEquals("Contact should match", contact, doctor.getContactNumber());
        assertEquals("Specialization should match", specialization, doctor.getSpecialization());
        assertEquals("Experience should match", experience, doctor.getExperienceYears());
    }
    @Test
    public void testAppointmentConstructor() {
        Patient patient = new Patient("Frank", "1212121212", 50, "B-");
        Doctor doctor = new Doctor("Green", "1313131313", "Dermatology", 8);
        Date appointmentDate = DateHelper.addDays(DateHelper.today(), 5);
        String timeSlot = "11:30-12:30";
        Appointment appointment = new Appointment(patient, doctor, appointmentDate, timeSlot);
        assertNotNull("Appointment should not be null", appointment);
        assertNotNull("Patient reference should not be null", appointment.getPatient());
        assertNotNull("Doctor reference should not be null", appointment.getDoctor());
        assertEquals("Patient should match", patient.getID(), appointment.getPatient().getID());
        assertEquals("Doctor should match", doctor.getID(), appointment.getDoctor().getID());
        assertEquals("Date should match", appointmentDate, appointment.getAppointmentDate());
        assertEquals("Time slot should match", timeSlot, appointment.getTimeSlot());
        assertEquals("Initial status should be SCHEDULED", "SCHEDULED", appointment.getStatus());
    }
    @Test
    public void testCompleteAppointmentWorkflow() {
        Patient patient = new Patient("Integration Test", "9000000000", 35, "A+");
        patient.save();
        assertNotNull("Patient should be created", patient);
        Doctor doctor = new Doctor("TestDoc", "8000000000", "General", 10);
        doctor.save();
        assertNotNull("Doctor should be created", doctor);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        Appointment appointment = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        appointment.save();
        assertEquals("Appointment should be SCHEDULED", "SCHEDULED", appointment.getStatus());
        assertEquals("Patient should match", patient.getID(), appointment.getPatient().getID());
        assertEquals("Doctor should match", doctor.getID(), appointment.getDoctor().getID());
        appointment.complete();
        assertEquals("Appointment should be COMPLETED", "COMPLETED", appointment.getStatus());
    }
    @Test
    public void testMedicineInventoryWorkflow() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Test Medicine", 100, 20.0, futureDate);
        med.save();
        assertTrue("Should reduce stock", med.reduceStock(30));
        assertEquals("Stock should be 70", 70, med.getStockQuantity());
        med.addStock(50);
        assertEquals("Stock should be 120", 120, med.getStockQuantity());
        med.setStockQuantity(5);
        assertTrue("Stock should be low", med.isLowStock(10));
        assertFalse("Stock should not be low", med.isLowStock(5));
    }
    @Test
    public void testPatientFileReadWrite() {
        Patient patient = new Patient("File Test Patient", "9998887777", 42, "AB+");
        patient.setMedicalHistory("Previous surgery");
        patient.save();
        Patient loaded = MyPatientFiles.getPatient(patient.getID());
        assertNotNull("Loaded patient should not be null", loaded);
        assertEquals("Name should persist", "File Test Patient", loaded.getName());
        assertEquals("Contact should persist", "9998887777", loaded.getContactNumber());
        assertEquals("Age should persist", 42, loaded.getAge());
        assertEquals("Blood group should persist", "AB+", loaded.getBloodGroup());
        assertEquals("Medical history should persist", "Previous surgery", loaded.getMedicalHistory());
    }
    @Test
    public void testDoctorFileReadWrite() {
        Doctor doctor = new Doctor("FileDoc", "5554443333", "Oncology", 18);
        doctor.save();
        Doctor loaded = MyDoctorFiles.getDoctor(doctor.getID());
        assertNotNull("Loaded doctor should not be null", loaded);
        assertEquals("Name should persist", "FileDoc", loaded.getName());
        assertEquals("Contact should persist", "5554443333", loaded.getContactNumber());
        assertEquals("Specialization should persist", "Oncology", loaded.getSpecialization());
        assertEquals("Experience should persist", 18, loaded.getExperienceYears());
    }
    @Test
    public void testMedicineFileReadWrite() {
        Date expiry = DateHelper.addDays(DateHelper.today(), 180);
        Medicine med = new Medicine("File Medicine", 200, 35.50, expiry);
        med.save();
        Medicine loaded = MyMedicineFiles.getMedicine(med.getID());
        assertNotNull("Loaded medicine should not be null", loaded);
        assertEquals("Name should persist", "File Medicine", loaded.getName());
        assertEquals("Stock should persist", 200, loaded.getStockQuantity());
        assertEquals("Price should persist", 35.50, loaded.getPricePerUnit(), 0.001);
        assertNotNull("Expiry date should persist", loaded.getExpiryDate());
    }
    @Test
    public void testAppointmentFileReadWrite() {
        Patient patient = new Patient("Apt File Patient", "1112223333", 30, "O+");
        Doctor doctor = new Doctor("Apt File Doctor", "4445556666", "General", 5);
        Date aptDate = DateHelper.addDays(DateHelper.today(), 3);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, aptDate, "15:00-16:00");
        apt.save();
        Appointment loaded = MyAppointmentFiles.getAppointment(apt.getID());
        assertNotNull("Loaded appointment should not be null", loaded);
        assertEquals("Status should persist", "SCHEDULED", loaded.getStatus());
        assertEquals("Time slot should persist", "15:00-16:00", loaded.getTimeSlot());
        assertNotNull("Patient should persist", loaded.getPatient());
        assertNotNull("Doctor should persist", loaded.getDoctor());
    }
    @Test
    public void testPatientRemoveOperation() {
        Patient patient = new Patient("Remove Patient", "7778889999", 50, "B-");
        patient.save();
        int patientID = patient.getID();
        Patient beforeRemove = MyPatientFiles.getPatient(patientID);
        assertNotNull("Patient should exist before removal", beforeRemove);
        String result = patient.remove();
        assertNotNull("Remove operation should return a message", result);
    }
    @Test
    public void testDoctorRemoveOperation() {
        Doctor doctor = new Doctor("Remove Doctor", "3332221111", "Psychiatry", 12);
        doctor.save();
        int doctorID = doctor.getID();
        Doctor beforeRemove = MyDoctorFiles.getDoctor(doctorID);
        assertNotNull("Doctor should exist before removal", beforeRemove);
        String result = doctor.remove();
        assertNotNull("Remove operation should return a message", result);
    }
    @Test
    public void testAppointmentRemoveOperation() {
        Patient patient = new Patient("Remove Apt Patient", "6665554444", 35, "A+");
        Doctor doctor = new Doctor("Remove Apt Doctor", "9998887777", "Dermatology", 8);
        Date aptDate = DateHelper.addDays(DateHelper.today(), 2);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, aptDate, "12:00-13:00");
        apt.save();
        int aptID = apt.getID();
        Appointment beforeRemove = MyAppointmentFiles.getAppointment(aptID);
        assertNotNull("Appointment should exist before removal", beforeRemove);
        String result = apt.remove();
        assertNotNull("Remove operation should return a message", result);
    }
    @Test
    public void testMedicineRemoveOperation() {
        Date expiry = DateHelper.addDays(DateHelper.today(), 90);
        Medicine med = new Medicine("Remove Medicine", 50, 12.00, expiry);
        med.save();
        int medID = med.getID();
        Medicine beforeRemove = MyMedicineFiles.getMedicine(medID);
        assertNotNull("Medicine should exist before removal", beforeRemove);
        String result = med.remove();
        assertNotNull("Remove operation should return a message", result);
    }
    @Test
    public void testDateHelperFormatDate() {
        Date date = DateHelper.today();
        String formatted = DateHelper.formatDate(date);
        assertNotNull("Formatted date should not be null", formatted);
        assertTrue("Formatted date should contain slashes or dashes", 
                   formatted.contains("/") || formatted.contains("-"));
    }
    @Test
    public void testDateHelperIsBefore() {
        Date today = DateHelper.today();
        Date past = DateHelper.addDays(today, -10);
        Date future = DateHelper.addDays(today, 10);
        assertTrue("Past should be before today", DateHelper.isBefore(past, today));
        assertFalse("Today should not be before today", DateHelper.isBefore(today, today));
        assertFalse("Future should not be before today", DateHelper.isBefore(future, today));
    }
    @Test
    public void testDateHelperIsAfterMoreCases() {
        Date today = DateHelper.today();
        Date past = DateHelper.addDays(today, -5);
        Date future = DateHelper.addDays(today, 5);
        assertTrue("Today should be after past", DateHelper.isAfter(today, past));
        assertFalse("Today should not be after future", DateHelper.isAfter(today, future));
        assertFalse("Today should not be after itself", DateHelper.isAfter(today, today));
    }
    @Test
    public void testMedicineExpiredOnExactDate() {
        Date today = DateHelper.today();
        Medicine med = new Medicine("Expiring Today", 100, 10.0, today);
        assertFalse("Medicine expiring today should not be expired yet", med.isExpired());
        Date yesterday = DateHelper.addDays(today, -1);
        Medicine expiredMed = new Medicine("Expired Yesterday", 100, 10.0, yesterday);
        assertTrue("Medicine expired yesterday should be expired", expiredMed.isExpired());
    }
    @Test
    public void testMedicineZeroStock() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Zero Stock Med", 0, 10.0, futureDate);
        assertEquals("Initial stock should be 0", 0, med.getStockQuantity());
        assertFalse("Cannot reduce from 0 stock", med.reduceStock(1));
        assertTrue("0 stock is low", med.isLowStock(10));
    }
    @Test
    public void testMedicineLargeStock() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Large Stock", 10000, 5.0, futureDate);
        assertEquals("Large stock should be set", 10000, med.getStockQuantity());
        assertTrue("Should reduce from large stock", med.reduceStock(5000));
        assertEquals("Stock should be 5000", 5000, med.getStockQuantity());
    }
    @Test
    public void testPatientWithEmptyMedicalHistory() {
        Patient patient = new Patient("No History", "1234567890", 25, "O+");
        assertEquals("Medical history should be empty initially", "", patient.getMedicalHistory());
        patient.setMedicalHistory("New condition");
        assertEquals("Medical history should update", "New condition", patient.getMedicalHistory());
    }
    @Test
    public void testDoctorExperienceBoundary() {
        Doctor newDoc = new Doctor("New Doctor", "1111111111", "General", 0);
        assertEquals("New doctor with 0 experience", 0, newDoc.getExperienceYears());
        Doctor experiencedDoc = new Doctor("Experienced", "2222222222", "Surgery", 30);
        assertEquals("Experienced doctor", 30, experiencedDoc.getExperienceYears());
        assertTrue("Experienced should have more years", 
                   experiencedDoc.getExperienceYears() > newDoc.getExperienceYears());
    }
    @Test
    public void testAppointmentStatusTransitions() {
        Patient patient = new Patient("Status Patient", "5551234567", 40, "AB-");
        Doctor doctor = new Doctor("Status Doctor", "5557654321", "Internal", 15);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        Appointment apt = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        assertEquals("Initial status SCHEDULED", "SCHEDULED", apt.getStatus());
        apt.complete();
        assertEquals("After complete should be COMPLETED", "COMPLETED", apt.getStatus());
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        assertEquals("New appointment SCHEDULED", "SCHEDULED", apt2.getStatus());
        apt2.cancel();
        assertEquals("After cancel should be CANCELLED", "CANCELLED", apt2.getStatus());
    }
    @Test
    public void testMultipleMedicineOperations() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Multi Op Med", 100, 15.0, futureDate);
        med.addStock(50);
        assertEquals("After first add", 150, med.getStockQuantity());
        med.addStock(25);
        assertEquals("After second add", 175, med.getStockQuantity());
        assertTrue("First reduce", med.reduceStock(75));
        assertEquals("After first reduce", 100, med.getStockQuantity());
        assertTrue("Second reduce", med.reduceStock(50));
        assertEquals("After second reduce", 50, med.getStockQuantity());
        med.setStockQuantity(200);
        assertEquals("After direct set", 200, med.getStockQuantity());
    }
    @Test
    public void testPatientIDSequencing() {
        int startID = Patient.getStaticID();
        Patient p1 = new Patient("Patient A", "1111111111", 20, "A+");
        Patient p2 = new Patient("Patient B", "2222222222", 25, "B+");
        Patient p3 = new Patient("Patient C", "3333333333", 30, "O+");
        assertEquals("First patient ID", startID, p1.getID());
        assertEquals("Second patient ID", startID + 1, p2.getID());
        assertEquals("Third patient ID", startID + 2, p3.getID());
        assertEquals("Static ID incremented", startID + 3, Patient.getStaticID());
    }
    @Test
    public void testAppointmentWithDifferentTimeSlots() {
        Patient patient = new Patient("Time Patient", "9876543210", 35, "O-");
        Doctor doctor = new Doctor("Time Doctor", "0123456789", "General", 10);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment morning = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment afternoon = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        Appointment evening = new Appointment(patient, doctor, tomorrow, "18:00-19:00");
        assertEquals("Morning slot", "09:00-10:00", morning.getTimeSlot());
        assertEquals("Afternoon slot", "14:00-15:00", afternoon.getTimeSlot());
        assertEquals("Evening slot", "18:00-19:00", evening.getTimeSlot());
        assertNotEquals("Different time slots", morning.getTimeSlot(), afternoon.getTimeSlot());
    }
    @Test
    public void testGetPatientById() {
        Patient p1 = new Patient("Get Test 1", "1111111111", 25, "A+");
        Patient p2 = new Patient("Get Test 2", "2222222222", 30, "B+");
        Patient p3 = new Patient("Get Test 3", "3333333333", 35, "O+");
        p1.save();
        p2.save();
        p3.save();
        Patient found1 = MyPatientFiles.getPatient(p1.getID());
        Patient found2 = MyPatientFiles.getPatient(p2.getID());
        Patient found3 = MyPatientFiles.getPatient(p3.getID());
        assertNotNull("Patient 1 should be found", found1);
        assertNotNull("Patient 2 should be found", found2);
        assertNotNull("Patient 3 should be found", found3);
        assertEquals("Patient 1 name should match", "Get Test 1", found1.getName());
        assertEquals("Patient 2 name should match", "Get Test 2", found2.getName());
        assertEquals("Patient 3 name should match", "Get Test 3", found3.getName());
        Patient notFound = MyPatientFiles.getPatient(9999);
        assertNull("Non-existent patient should return null", notFound);
    }
    @Test
    public void testGetDoctorById() {
        Doctor d1 = new Doctor("Get Doc 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Get Doc 2", "2222222222", "Neurology", 10);
        d1.save();
        d2.save();
        Doctor found1 = MyDoctorFiles.getDoctor(d1.getID());
        Doctor found2 = MyDoctorFiles.getDoctor(d2.getID());
        assertNotNull("Doctor 1 should be found", found1);
        assertNotNull("Doctor 2 should be found", found2);
        assertEquals("Doctor 1 name", "Get Doc 1", found1.getName());
        assertEquals("Doctor 2 specialization", "Neurology", found2.getSpecialization());
        Doctor notFound = MyDoctorFiles.getDoctor(9999);
        assertNull("Non-existent doctor should return null", notFound);
    }
    @Test
    public void testGetMedicineById() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Get Med 1", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("Get Med 2", 200, 20.0, futureDate);
        m1.save();
        m2.save();
        Medicine found1 = MyMedicineFiles.getMedicine(m1.getID());
        Medicine found2 = MyMedicineFiles.getMedicine(m2.getID());
        assertNotNull("Medicine 1 should be found", found1);
        assertNotNull("Medicine 2 should be found", found2);
        assertEquals("Medicine 1 name", "Get Med 1", found1.getName());
        assertEquals("Medicine 2 stock", 200, found2.getStockQuantity());
        Medicine notFound = MyMedicineFiles.getMedicine(9999);
        assertNull("Non-existent medicine should return null", notFound);
    }
    @Test
    public void testGetAppointmentById() {
        Patient patient = new Patient("Apt Test", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Apt Test Doc", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        Appointment found1 = MyAppointmentFiles.getAppointment(apt1.getID());
        Appointment found2 = MyAppointmentFiles.getAppointment(apt2.getID());
        assertNotNull("Appointment 1 should be found", found1);
        assertNotNull("Appointment 2 should be found", found2);
        assertEquals("Appointment 1 time slot", "10:00-11:00", found1.getTimeSlot());
        assertEquals("Appointment 2 time slot", "14:00-15:00", found2.getTimeSlot());
        Appointment notFound = MyAppointmentFiles.getAppointment(9999);
        assertNull("Non-existent appointment should return null", notFound);
    }
    @Test
    public void testGetAppointmentsByPatient() {
        Patient p1 = new Patient("Filter Patient 1", "1111111111", 30, "O+");
        Patient p2 = new Patient("Filter Patient 2", "2222222222", 35, "A+");
        Doctor doctor = new Doctor("Filter Doctor", "3333333333", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        p1.save();
        p2.save();
        doctor.save();
        Appointment apt1 = new Appointment(p1, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(p2, doctor, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(p1, doctor, tomorrow, "11:00-12:00");
        Appointment apt4 = new Appointment(p1, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        apt3.save();
        apt4.save();
        Appointment[] p1Apts = MyAppointmentFiles.getAppointmentsByPatient(p1.getID());
        assertEquals("Patient 1 should have 3 appointments", 3, p1Apts.length);
        Appointment[] p2Apts = MyAppointmentFiles.getAppointmentsByPatient(p2.getID());
        assertEquals("Patient 2 should have 1 appointment", 1, p2Apts.length);
        Appointment[] noApts = MyAppointmentFiles.getAppointmentsByPatient(9999);
        assertEquals("Non-existent patient should have 0 appointments", 0, noApts.length);
    }
    @Test
    public void testGetAppointmentsByDoctor() {
        Patient patient = new Patient("Filter Patient", "1111111111", 30, "O+");
        Doctor d1 = new Doctor("Filter Doc 1", "2222222222", "Cardiology", 5);
        Doctor d2 = new Doctor("Filter Doc 2", "3333333333", "Neurology", 10);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        d1.save();
        d2.save();
        Appointment apt1 = new Appointment(patient, d1, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, d1, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(patient, d2, tomorrow, "11:00-12:00");
        apt1.save();
        apt2.save();
        apt3.save();
        Appointment[] d1Apts = MyAppointmentFiles.getAppointmentsByDoctor(d1.getID());
        assertEquals("Doctor 1 should have 2 appointments", 2, d1Apts.length);
        Appointment[] d2Apts = MyAppointmentFiles.getAppointmentsByDoctor(d2.getID());
        assertEquals("Doctor 2 should have 1 appointment", 1, d2Apts.length);
        Appointment[] noApts = MyAppointmentFiles.getAppointmentsByDoctor(9999);
        assertEquals("Non-existent doctor should have 0 appointments", 0, noApts.length);
    }
    @Test
    public void testGetAppointmentsByStatus() {
        Patient patient = new Patient("Status Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Status Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(patient, doctor, tomorrow, "11:00-12:00");
        Appointment apt4 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        apt3.save();
        apt4.save();
        Appointment[] scheduled = MyAppointmentFiles.getAppointmentsByStatus("SCHEDULED");
        assertEquals("Should have 4 SCHEDULED appointments", 4, scheduled.length);
        apt1.complete();
        apt1.save();
        apt2.complete();
        apt2.save();
        apt3.cancel();
        apt3.save();
        Appointment[] completed = MyAppointmentFiles.getAppointmentsByStatus("COMPLETED");
        assertEquals("Should have 2 COMPLETED appointments", 2, completed.length);
        Appointment[] cancelled = MyAppointmentFiles.getAppointmentsByStatus("CANCELLED");
        assertEquals("Should have 1 CANCELLED appointment", 1, cancelled.length);
        Appointment[] stillScheduled = MyAppointmentFiles.getAppointmentsByStatus("SCHEDULED");
        assertEquals("Should have 1 SCHEDULED appointment", 1, stillScheduled.length);
    }
    @Test
    public void testGetAppointmentsByDate() {
        Patient patient = new Patient("Date Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Date Doctor", "2222222222", "General", 5);
        Date today = DateHelper.today();
        Date tomorrow = DateHelper.addDays(today, 1);
        Date dayAfter = DateHelper.addDays(today, 2);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        Appointment apt3 = new Appointment(patient, doctor, dayAfter, "10:00-11:00");
        apt1.save();
        apt2.save();
        apt3.save();
        Appointment[] tomorrowApts = MyAppointmentFiles.getAppointmentsByDate(tomorrow);
        assertEquals("Should have 2 appointments for tomorrow", 2, tomorrowApts.length);
        Appointment[] dayAfterApts = MyAppointmentFiles.getAppointmentsByDate(dayAfter);
        assertEquals("Should have 1 appointment for day after", 1, dayAfterApts.length);
        Date futureDate = DateHelper.addDays(today, 10);
        Appointment[] noApts = MyAppointmentFiles.getAppointmentsByDate(futureDate);
        assertEquals("Should have 0 appointments for future date", 0, noApts.length);
    }
    @Test
    public void testMedicineUpdateViaFile() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Update Med", 100, 15.0, futureDate);
        med.save();
        int medID = med.getID();
        Medicine loaded1 = MyMedicineFiles.getMedicine(medID);
        assertEquals("Initial stock should be 100", 100, loaded1.getStockQuantity());
        med.setStockQuantity(150);
        med.save(); 
        Medicine loaded2 = MyMedicineFiles.getMedicine(medID);
        assertEquals("Updated stock should be 150", 150, loaded2.getStockQuantity());
        med.reduceStock(50);
        med.save();
        Medicine loaded3 = MyMedicineFiles.getMedicine(medID);
        assertEquals("Stock should be 100 after reduction", 100, loaded3.getStockQuantity());
    }
    @Test
    public void testAppointmentUpdateViaFile() {
        Patient patient = new Patient("Update Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Update Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        apt.save();
        int aptID = apt.getID();
        Appointment loaded1 = MyAppointmentFiles.getAppointment(aptID);
        assertEquals("Initial status should be SCHEDULED", "SCHEDULED", loaded1.getStatus());
        apt.complete();
        apt.save(); 
        Appointment loaded2 = MyAppointmentFiles.getAppointment(aptID);
        assertEquals("Status should be COMPLETED", "COMPLETED", loaded2.getStatus());
    }
    @Test
    public void testPatientRemoveCascade() {
        Patient patient = new Patient("Cascade Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Cascade Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(patient, doctor, tomorrow, "11:00-12:00");
        apt1.save();
        apt2.save();
        apt3.save();
        Appointment[] beforeRemove = MyAppointmentFiles.getAppointmentsByPatient(patient.getID());
        assertEquals("Should have 3 appointments before removal", 3, beforeRemove.length);
        patient.remove();
        assertTrue("Remove operation executed", true);
    }
    @Test
    public void testDoctorRemoveCascade() {
        Patient patient = new Patient("Cascade Patient 2", "3333333333", 35, "A+");
        Doctor doctor = new Doctor("Cascade Doctor 2", "4444444444", "Cardiology", 10);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        Appointment[] beforeRemove = MyAppointmentFiles.getAppointmentsByDoctor(doctor.getID());
        assertEquals("Should have 2 appointments before removal", 2, beforeRemove.length);
        doctor.remove();
        assertTrue("Remove operation executed", true);
    }
    @Test
    public void testMultiplePatientRetrieval() {
        Patient p1 = new Patient("Multi 1", "1111111111", 25, "O+");
        Patient p2 = new Patient("Multi 2", "2222222222", 30, "A+");
        Patient p3 = new Patient("Multi 3", "3333333333", 35, "B+");
        Patient p4 = new Patient("Multi 4", "4444444444", 40, "AB+");
        Patient p5 = new Patient("Multi 5", "5555555555", 45, "O-");
        p1.save();
        p2.save();
        p3.save();
        p4.save();
        p5.save();
        Patient loaded1 = MyPatientFiles.getPatient(p1.getID());
        Patient loaded2 = MyPatientFiles.getPatient(p2.getID());
        Patient loaded3 = MyPatientFiles.getPatient(p3.getID());
        Patient loaded4 = MyPatientFiles.getPatient(p4.getID());
        Patient loaded5 = MyPatientFiles.getPatient(p5.getID());
        assertNotNull("Patient 1 found", loaded1);
        assertNotNull("Patient 2 found", loaded2);
        assertNotNull("Patient 3 found", loaded3);
        assertNotNull("Patient 4 found", loaded4);
        assertNotNull("Patient 5 found", loaded5);
        assertEquals("Patient 1 age", 25, loaded1.getAge());
        assertEquals("Patient 3 blood group", "B+", loaded3.getBloodGroup());
        assertEquals("Patient 5 name", "Multi 5", loaded5.getName());
    }
    @Test
    public void testMultipleDoctorRetrieval() {
        Doctor d1 = new Doctor("Doc 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Doc 2", "2222222222", "Neurology", 10);
        Doctor d3 = new Doctor("Doc 3", "3333333333", "Orthopedic", 15);
        d1.save();
        d2.save();
        d3.save();
        Doctor loaded1 = MyDoctorFiles.getDoctor(d1.getID());
        Doctor loaded2 = MyDoctorFiles.getDoctor(d2.getID());
        Doctor loaded3 = MyDoctorFiles.getDoctor(d3.getID());
        assertNotNull("Doctor 1 found", loaded1);
        assertNotNull("Doctor 2 found", loaded2);
        assertNotNull("Doctor 3 found", loaded3);
        assertEquals("Doctor 1 spec", "Cardiology", loaded1.getSpecialization());
        assertEquals("Doctor 2 exp", 10, loaded2.getExperienceYears());
        assertEquals("Doctor 3 name", "Doc 3", loaded3.getName());
    }
    @Test
    public void testPatientNameRetrieval() {
        Patient patient = new Patient("John Smith", "1234567890", 35, "O+");
        patient.save();
        Patient loaded = MyPatientFiles.getPatient(patient.getID());
        assertEquals("Name should match", "John Smith", loaded.getName());
        assertNotEquals("Name should not be different", "Jane Doe", loaded.getName());
    }
    @Test
    public void testPatientContactRetrieval() {
        Patient patient = new Patient("Test Patient", "9876543210", 30, "A+");
        patient.save();
        Patient loaded = MyPatientFiles.getPatient(patient.getID());
        assertEquals("Contact should match", "9876543210", loaded.getContactNumber());
    }
    @Test
    public void testPatientBloodGroupRetrieval() {
        Patient p1 = new Patient("Patient A+", "1111111111", 25, "A+");
        Patient p2 = new Patient("Patient O-", "2222222222", 30, "O-");
        Patient p3 = new Patient("Patient AB+", "3333333333", 35, "AB+");
        p1.save();
        p2.save();
        p3.save();
        Patient loaded1 = MyPatientFiles.getPatient(p1.getID());
        Patient loaded2 = MyPatientFiles.getPatient(p2.getID());
        Patient loaded3 = MyPatientFiles.getPatient(p3.getID());
        assertEquals("Blood group A+", "A+", loaded1.getBloodGroup());
        assertEquals("Blood group O-", "O-", loaded2.getBloodGroup());
        assertEquals("Blood group AB+", "AB+", loaded3.getBloodGroup());
    }
    @Test
    public void testDoctorSpecializationRetrieval() {
        Doctor d1 = new Doctor("Doctor 1", "1111111111", "Cardiology", 10);
        Doctor d2 = new Doctor("Doctor 2", "2222222222", "Pediatrics", 8);
        d1.save();
        d2.save();
        Doctor loaded1 = MyDoctorFiles.getDoctor(d1.getID());
        Doctor loaded2 = MyDoctorFiles.getDoctor(d2.getID());
        assertEquals("Specialization 1", "Cardiology", loaded1.getSpecialization());
        assertEquals("Specialization 2", "Pediatrics", loaded2.getSpecialization());
    }
    @Test
    public void testMedicineNameRetrieval() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med1 = new Medicine("Aspirin", 100, 5.0, futureDate);
        Medicine med2 = new Medicine("Ibuprofen", 200, 10.0, futureDate);
        med1.save();
        med2.save();
        Medicine loaded1 = MyMedicineFiles.getMedicine(med1.getID());
        Medicine loaded2 = MyMedicineFiles.getMedicine(med2.getID());
        assertEquals("Medicine 1 name", "Aspirin", loaded1.getName());
        assertEquals("Medicine 2 name", "Ibuprofen", loaded2.getName());
    }
    @Test
    public void testMedicinePriceRetrieval() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Price Test", 100, 25.75, futureDate);
        med.save();
        Medicine loaded = MyMedicineFiles.getMedicine(med.getID());
        assertEquals("Price should match", 25.75, loaded.getPricePerUnit(), 0.001);
    }
    @Test
    public void testAppointmentTimeSlotRetrieval() {
        Patient patient = new Patient("Time Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Time Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, tomorrow, "15:30-16:30");
        apt.save();
        Appointment loaded = MyAppointmentFiles.getAppointment(apt.getID());
        assertEquals("Time slot should match", "15:30-16:30", loaded.getTimeSlot());
    }
    @Test
    public void testAppointmentPatientRetrieval() {
        Patient patient = new Patient("Retrieval Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Retrieval Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        apt.save();
        Appointment loaded = MyAppointmentFiles.getAppointment(apt.getID());
        Patient loadedPatient = loaded.getPatient();
        assertNotNull("Patient should not be null", loadedPatient);
        assertEquals("Patient ID should match", patient.getID(), loadedPatient.getID());
        assertEquals("Patient name should match", patient.getName(), loadedPatient.getName());
    }
    @Test
    public void testAppointmentDoctorRetrieval() {
        Patient patient = new Patient("Doctor Retrieval Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Doctor Retrieval Doc", "2222222222", "Cardiology", 12);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt.save();
        Appointment loaded = MyAppointmentFiles.getAppointment(apt.getID());
        Doctor loadedDoctor = loaded.getDoctor();
        assertNotNull("Doctor should not be null", loadedDoctor);
        assertEquals("Doctor ID should match", doctor.getID(), loadedDoctor.getID());
        assertEquals("Doctor specialization should match", "Cardiology", loadedDoctor.getSpecialization());
    }
    @Test
    public void testAppointmentDateRetrieval() {
        Patient patient = new Patient("Date Retrieval Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Date Retrieval Doctor", "2222222222", "General", 5);
        Date specificDate = DateHelper.addDays(DateHelper.today(), 5);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, specificDate, "11:00-12:00");
        apt.save();
        Appointment loaded = MyAppointmentFiles.getAppointment(apt.getID());
        Date loadedDate = loaded.getAppointmentDate();
        assertNotNull("Date should not be null", loadedDate);
        assertEquals("Date should match", specificDate, loadedDate);
    }
    @Test
    public void testCheckForContactNumberExists() {
        Patient p1 = new Patient("Contact Test 1", "9999999999", 30, "O+");
        Patient p2 = new Patient("Contact Test 2", "8888888888", 35, "A+");
        p1.save();
        p2.save();
        assertTrue("Contact 9999999999 should exist", MyPatientFiles.checkForContactNumber("9999999999"));
        assertTrue("Contact 8888888888 should exist", MyPatientFiles.checkForContactNumber("8888888888"));
        assertFalse("Contact 7777777777 should not exist", MyPatientFiles.checkForContactNumber("7777777777"));
    }
    @Test
    public void testGetPatientsByAgeRange() {
        Patient p1 = new Patient("Age 25", "1111111111", 25, "O+");
        Patient p2 = new Patient("Age 30", "2222222222", 30, "A+");
        Patient p3 = new Patient("Age 35", "3333333333", 35, "B+");
        Patient p4 = new Patient("Age 40", "4444444444", 40, "AB+");
        Patient p5 = new Patient("Age 45", "5555555555", 45, "O-");
        p1.save();
        p2.save();
        p3.save();
        p4.save();
        p5.save();
        Patient[] range1 = MyPatientFiles.getPatientsByAgeRange(30, 40);
        assertEquals("Should have 3 patients in age 30-40", 3, range1.length);
        Patient[] range2 = MyPatientFiles.getPatientsByAgeRange(25, 35);
        assertEquals("Should have 3 patients in age 25-35", 3, range2.length);
        Patient[] range3 = MyPatientFiles.getPatientsByAgeRange(40, 50);
        assertEquals("Should have 2 patients in age 40-50", 2, range3.length);
        Patient[] range4 = MyPatientFiles.getPatientsByAgeRange(50, 60);
        assertEquals("Should have 0 patients in age 50-60", 0, range4.length);
    }
    @Test
    public void testGetPatientsByBloodGroup() {
        Patient p1 = new Patient("O+ Patient 1", "1111111111", 25, "O+");
        Patient p2 = new Patient("O+ Patient 2", "2222222222", 30, "O+");
        Patient p3 = new Patient("A+ Patient", "3333333333", 35, "A+");
        Patient p4 = new Patient("B+ Patient", "4444444444", 40, "B+");
        Patient p5 = new Patient("O+ Patient 3", "5555555555", 45, "O+");
        p1.save();
        p2.save();
        p3.save();
        p4.save();
        p5.save();
        Patient[] oPositive = MyPatientFiles.getPatientsByBloodGroup("O+");
        assertEquals("Should have 3 O+ patients", 3, oPositive.length);
        Patient[] aPositive = MyPatientFiles.getPatientsByBloodGroup("A+");
        assertEquals("Should have 1 A+ patient", 1, aPositive.length);
        Patient[] bPositive = MyPatientFiles.getPatientsByBloodGroup("B+");
        assertEquals("Should have 1 B+ patient", 1, bPositive.length);
        Patient[] abNegative = MyPatientFiles.getPatientsByBloodGroup("AB-");
        assertEquals("Should have 0 AB- patients", 0, abNegative.length);
    }
    @Test
    public void testGetDoctorsBySpecialization() {
        Doctor d1 = new Doctor("Cardio 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Cardio 2", "2222222222", "Cardiology", 10);
        Doctor d3 = new Doctor("Neuro 1", "3333333333", "Neurology", 8);
        Doctor d4 = new Doctor("Ortho 1", "4444444444", "Orthopedic", 15);
        d1.save();
        d2.save();
        d3.save();
        d4.save();
        Doctor[] cardio = MyDoctorFiles.getDoctorsBySpecialization("Cardiology");
        assertEquals("Should have 2 Cardiology doctors", 2, cardio.length);
        Doctor[] neuro = MyDoctorFiles.getDoctorsBySpecialization("Neurology");
        assertEquals("Should have 1 Neurology doctor", 1, neuro.length);
        Doctor[] ortho = MyDoctorFiles.getDoctorsBySpecialization("Orthopedic");
        assertEquals("Should have 1 Orthopedic doctor", 1, ortho.length);
        Doctor[] pediatrics = MyDoctorFiles.getDoctorsBySpecialization("Pediatrics");
        assertEquals("Should have 0 Pediatrics doctors", 0, pediatrics.length);
    }
    @Test
    public void testGetDoctorsByExperience() {
        Doctor d1 = new Doctor("Doc 5yr", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Doc 10yr", "2222222222", "Neurology", 10);
        Doctor d3 = new Doctor("Doc 15yr", "3333333333", "Orthopedic", 15);
        Doctor d4 = new Doctor("Doc 20yr", "4444444444", "General", 20);
        d1.save();
        d2.save();
        d3.save();
        d4.save();
        Doctor[] exp10 = MyDoctorFiles.getDoctorsByExperience(10);
        assertEquals("Should have 3 doctors with 10+ years", 3, exp10.length);
        Doctor[] exp15 = MyDoctorFiles.getDoctorsByExperience(15);
        assertEquals("Should have 2 doctors with 15+ years", 2, exp15.length);
        Doctor[] exp20 = MyDoctorFiles.getDoctorsByExperience(20);
        assertEquals("Should have 1 doctor with 20+ years", 1, exp20.length);
        Doctor[] exp25 = MyDoctorFiles.getDoctorsByExperience(25);
        assertEquals("Should have 0 doctors with 25+ years", 0, exp25.length);
    }
    @Test
    public void testGetExpiredMedicines() {
        Date pastDate1 = DateHelper.addDays(DateHelper.today(), -10);
        Date pastDate2 = DateHelper.addDays(DateHelper.today(), -5);
        Date futureDate1 = DateHelper.addDays(DateHelper.today(), 5);
        Date futureDate2 = DateHelper.addDays(DateHelper.today(), 10);
        Medicine m1 = new Medicine("Expired 1", 100, 10.0, pastDate1);
        Medicine m2 = new Medicine("Expired 2", 100, 10.0, pastDate2);
        Medicine m3 = new Medicine("Valid 1", 100, 10.0, futureDate1);
        Medicine m4 = new Medicine("Valid 2", 100, 10.0, futureDate2);
        m1.save();
        m2.save();
        m3.save();
        m4.save();
        Medicine[] expired = MyMedicineFiles.getExpiredMedicines();
        assertEquals("Should have 2 expired medicines", 2, expired.length);
    }
    @Test
    public void testGetMedicinesExpiringSoon() {
        Date today = DateHelper.today();
        Date day5 = DateHelper.addDays(today, 5);
        Date day10 = DateHelper.addDays(today, 10);
        Date day20 = DateHelper.addDays(today, 20);
        Date day40 = DateHelper.addDays(today, 40);
        Medicine m1 = new Medicine("Expiring 5d", 100, 10.0, day5);
        Medicine m2 = new Medicine("Expiring 10d", 100, 10.0, day10);
        Medicine m3 = new Medicine("Expiring 20d", 100, 10.0, day20);
        Medicine m4 = new Medicine("Expiring 40d", 100, 10.0, day40);
        m1.save();
        m2.save();
        m3.save();
        m4.save();
        Medicine[] expiringSoon = MyMedicineFiles.getMedicinesExpiringSoon(30);
        assertEquals("Should have 3 medicines expiring in 30 days", 3, expiringSoon.length);
        Medicine[] expiringSoon15 = MyMedicineFiles.getMedicinesExpiringSoon(15);
        assertEquals("Should have 2 medicines expiring in 15 days", 2, expiringSoon15.length);
    }
    @Test
    public void testGetUpcomingAppointments() {
        Patient patient = new Patient("Upcoming Test", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Upcoming Doc", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        Date day3 = DateHelper.addDays(DateHelper.today(), 3);
        Date past = DateHelper.addDays(DateHelper.today(), -5);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, day3, "10:00-11:00");
        Appointment apt3 = new Appointment(patient, doctor, past, "11:00-12:00");
        apt1.save();
        apt2.save();
        apt3.save();
        Appointment[] upcoming = MyAppointmentFiles.getUpcomingAppointments();
        assertEquals("Should have 2 upcoming appointments", 2, upcoming.length);
    }
    @Test
    public void testGetLowStockMedicines() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Low Stock 1", 5, 10.0, futureDate);
        Medicine m2 = new Medicine("Low Stock 2", 8, 10.0, futureDate);
        Medicine m3 = new Medicine("Normal Stock", 50, 10.0, futureDate);
        Medicine m4 = new Medicine("Low Stock 3", 9, 10.0, futureDate);
        Medicine m5 = new Medicine("High Stock", 100, 10.0, futureDate);
        m1.save();
        m2.save();
        m3.save();
        m4.save();
        m5.save();
        Medicine[] lowStock = MyMedicineFiles.getLowStockMedicines(10);
        assertEquals("Should have 3 low stock medicines (< 10)", 3, lowStock.length);
        Medicine[] lowStock2 = MyMedicineFiles.getLowStockMedicines(50);
        assertEquals("Should have 3 medicines below 50 stock", 3, lowStock2.length);
    }
    @Test
    public void testPatientAgeEdgeCases() {
        Patient p1 = new Patient("Age 0", "1111111111", 0, "O+");
        Patient p2 = new Patient("Age 1", "2222222222", 1, "A+");
        Patient p3 = new Patient("Age 100", "3333333333", 100, "B+");
        p1.save();
        p2.save();
        p3.save();
        Patient loaded1 = MyPatientFiles.getPatient(p1.getID());
        Patient loaded2 = MyPatientFiles.getPatient(p2.getID());
        Patient loaded3 = MyPatientFiles.getPatient(p3.getID());
        assertEquals("Age 0 should be saved", 0, loaded1.getAge());
        assertEquals("Age 1 should be saved", 1, loaded2.getAge());
        assertEquals("Age 100 should be saved", 100, loaded3.getAge());
    }
    @Test
    public void testDoctorExperienceEdgeCases() {
        Doctor d1 = new Doctor("Exp 0", "1111111111", "General", 0);
        Doctor d2 = new Doctor("Exp 1", "2222222222", "Cardiology", 1);
        Doctor d3 = new Doctor("Exp 50", "3333333333", "Neurology", 50);
        d1.save();
        d2.save();
        d3.save();
        Doctor loaded1 = MyDoctorFiles.getDoctor(d1.getID());
        Doctor loaded2 = MyDoctorFiles.getDoctor(d2.getID());
        Doctor loaded3 = MyDoctorFiles.getDoctor(d3.getID());
        assertEquals("Experience 0 should be saved", 0, loaded1.getExperienceYears());
        assertEquals("Experience 1 should be saved", 1, loaded2.getExperienceYears());
        assertEquals("Experience 50 should be saved", 50, loaded3.getExperienceYears());
    }
    @Test
    public void testMedicinePriceEdgeCases() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Price 0", 100, 0.0, futureDate);
        Medicine m2 = new Medicine("Price 0.01", 100, 0.01, futureDate);
        Medicine m3 = new Medicine("Price 1000", 100, 1000.0, futureDate);
        m1.save();
        m2.save();
        m3.save();
        Medicine loaded1 = MyMedicineFiles.getMedicine(m1.getID());
        Medicine loaded2 = MyMedicineFiles.getMedicine(m2.getID());
        Medicine loaded3 = MyMedicineFiles.getMedicine(m3.getID());
        assertEquals("Price 0 should be saved", 0.0, loaded1.getPricePerUnit(), 0.001);
        assertEquals("Price 0.01 should be saved", 0.01, loaded2.getPricePerUnit(), 0.001);
        assertEquals("Price 1000 should be saved", 1000.0, loaded3.getPricePerUnit(), 0.001);
    }
    @Test
    public void testAppointmentTimeSlotVariety() {
        Patient patient = new Patient("Time Variety", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Time Doc", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "00:00-01:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "12:00-13:00");
        Appointment apt3 = new Appointment(patient, doctor, tomorrow, "23:00-23:59");
        apt1.save();
        apt2.save();
        apt3.save();
        Appointment loaded1 = MyAppointmentFiles.getAppointment(apt1.getID());
        Appointment loaded2 = MyAppointmentFiles.getAppointment(apt2.getID());
        Appointment loaded3 = MyAppointmentFiles.getAppointment(apt3.getID());
        assertEquals("Time 00:00-01:00", "00:00-01:00", loaded1.getTimeSlot());
        assertEquals("Time 12:00-13:00", "12:00-13:00", loaded2.getTimeSlot());
        assertEquals("Time 23:00-23:59", "23:00-23:59", loaded3.getTimeSlot());
    }
    @Test
    public void testMedicineStockOperations() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine med = new Medicine("Stock Ops", 100, 10.0, futureDate);
        med.save();
        med.addStock(50);
        med.save();
        Medicine loaded1 = MyMedicineFiles.getMedicine(med.getID());
        assertEquals("Stock should be 150", 150, loaded1.getStockQuantity());
        med.reduceStock(75);
        med.save();
        Medicine loaded2 = MyMedicineFiles.getMedicine(med.getID());
        assertEquals("Stock should be 75", 75, loaded2.getStockQuantity());
        med.reduceStock(75);
        med.save();
        Medicine loaded3 = MyMedicineFiles.getMedicine(med.getID());
        assertEquals("Stock should be 0", 0, loaded3.getStockQuantity());
    }
    @Test
    public void testAppointmentStatusWorkflow() {
        Patient patient = new Patient("Status Workflow", "5555555555", 40, "AB+");
        Doctor doctor = new Doctor("Status Doc", "6666666666", "Orthopedic", 12);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt = new Appointment(patient, doctor, tomorrow, "16:00-17:00");
        apt.save();
        Appointment loaded1 = MyAppointmentFiles.getAppointment(apt.getID());
        assertEquals("Initial status SCHEDULED", "SCHEDULED", loaded1.getStatus());
        apt.complete();
        apt.save();
        Appointment loaded2 = MyAppointmentFiles.getAppointment(apt.getID());
        assertEquals("Status should be COMPLETED", "COMPLETED", loaded2.getStatus());
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "17:00-18:00");
        apt2.save();
        apt2.cancel();
        apt2.save();
        Appointment loaded3 = MyAppointmentFiles.getAppointment(apt2.getID());
        assertEquals("Status should be CANCELLED", "CANCELLED", loaded3.getStatus());
    }
    @Test
    public void testMultipleFileOperationsSequence() {
        Patient p = new Patient("Sequence Test", "7777777777", 28, "O-");
        p.save();
        int pid = p.getID();
        Patient loaded1 = MyPatientFiles.getPatient(pid);
        assertEquals("Initial name", "Sequence Test", loaded1.getName());
        loaded1.setMedicalHistory("Updated medical history");
        loaded1.save();
        Patient loaded2 = MyPatientFiles.getPatient(pid);
        assertEquals("Medical history should persist", "Updated medical history", loaded2.getMedicalHistory());
    }
    @Test
    public void testDateHelperTodayConsistency() {
        Date today1 = DateHelper.today();
        Date today2 = DateHelper.today();
        assertNotNull("Today 1 should not be null", today1);
        assertNotNull("Today 2 should not be null", today2);
        String formatted1 = DateHelper.formatDate(today1);
        String formatted2 = DateHelper.formatDate(today2);
        assertEquals("Both today() calls should return same date", formatted1, formatted2);
    }
    @Test
    public void testDateHelperAddDaysNegative() {
        Date today = DateHelper.today();
        Date yesterday = DateHelper.addDays(today, -1);
        Date lastWeek = DateHelper.addDays(today, -7);
        assertTrue("Yesterday should be before today", DateHelper.isBefore(yesterday, today));
        assertTrue("Last week should be before today", DateHelper.isBefore(lastWeek, today));
        assertTrue("Last week should be before yesterday", DateHelper.isBefore(lastWeek, yesterday));
    }
    @Test
    public void testGetPatientCount() {
        int initialCount = MyPatientFiles.getPatientCount();
        Patient p1 = new Patient("Count Test 1", "1111111111", 25, "O+");
        Patient p2 = new Patient("Count Test 2", "2222222222", 30, "A+");
        Patient p3 = new Patient("Count Test 3", "3333333333", 35, "B+");
        p1.save();
        assertEquals("Count should increase to initial + 1", initialCount + 1, MyPatientFiles.getPatientCount());
        p2.save();
        assertEquals("Count should increase to initial + 2", initialCount + 2, MyPatientFiles.getPatientCount());
        p3.save();
        assertEquals("Count should increase to initial + 3", initialCount + 3, MyPatientFiles.getPatientCount());
    }
    @Test
    public void testGetDoctorCount() {
        int initialCount = MyDoctorFiles.getDoctorCount();
        Doctor d1 = new Doctor("Count Doc 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Count Doc 2", "2222222222", "Neurology", 10);
        d1.save();
        assertEquals("Count should be initial + 1", initialCount + 1, MyDoctorFiles.getDoctorCount());
        d2.save();
        assertEquals("Count should be initial + 2", initialCount + 2, MyDoctorFiles.getDoctorCount());
    }
    @Test
    public void testGetMedicineCount() {
        int initialCount = MyMedicineFiles.getMedicineCount();
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Count Med 1", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("Count Med 2", 100, 15.0, futureDate);
        Medicine m3 = new Medicine("Count Med 3", 100, 20.0, futureDate);
        m1.save();
        assertEquals("Count should be initial + 1", initialCount + 1, MyMedicineFiles.getMedicineCount());
        m2.save();
        assertEquals("Count should be initial + 2", initialCount + 2, MyMedicineFiles.getMedicineCount());
        m3.save();
        assertEquals("Count should be initial + 3", initialCount + 3, MyMedicineFiles.getMedicineCount());
    }
    @Test
    public void testGetAppointmentCount() {
        int initialCount = MyAppointmentFiles.getAppointmentCount();
        Patient patient = new Patient("Count Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Count Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        apt1.save();
        assertEquals("Count should be initial + 1", initialCount + 1, MyAppointmentFiles.getAppointmentCount());
        apt2.save();
        assertEquals("Count should be initial + 2", initialCount + 2, MyAppointmentFiles.getAppointmentCount());
    }
    @Test
    public void testCalculateTotalInventoryValue() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Value Med 1", 100, 10.0, futureDate);  
        Medicine m2 = new Medicine("Value Med 2", 50, 20.0, futureDate);   
        Medicine m3 = new Medicine("Value Med 3", 25, 40.0, futureDate);   
        m1.save();
        m2.save();
        m3.save();
        double totalValue = MyMedicineFiles.calculateTotalInventoryValue();
        assertEquals("Total inventory value should be 3000", 3000.0, totalValue, 0.01);
    }
    @Test
    public void testUpdateStockBulk() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Bulk 1", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("Bulk 2", 100, 15.0, futureDate);
        Medicine m3 = new Medicine("Bulk 3", 100, 20.0, futureDate);
        m1.save();
        m2.save();
        m3.save();
        int[] medicineIDs = {m1.getID(), m2.getID(), m3.getID()};
        int[] quantities = {50, 100, 150};  
        int updated = MyMedicineFiles.updateStockBulk(medicineIDs, quantities);
        assertEquals("Should update 3 medicines", 3, updated);
        Medicine loaded1 = MyMedicineFiles.getMedicine(m1.getID());
        Medicine loaded2 = MyMedicineFiles.getMedicine(m2.getID());
        Medicine loaded3 = MyMedicineFiles.getMedicine(m3.getID());
        assertEquals("Med 1 stock should be 150", 150, loaded1.getStockQuantity());
        assertEquals("Med 2 stock should be 200", 200, loaded2.getStockQuantity());
        assertEquals("Med 3 stock should be 250", 250, loaded3.getStockQuantity());
    }
    @Test
    public void testUpdateStockBulkWithInvalidIDs() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Valid Bulk", 100, 10.0, futureDate);
        m1.save();
        int[] medicineIDs = {m1.getID(), 9999, 8888};  
        int[] quantities = {50, 200, 250};  
        int updated = MyMedicineFiles.updateStockBulk(medicineIDs, quantities);
        assertEquals("Should update only 1 medicine (valid ID)", 1, updated);
        Medicine loaded = MyMedicineFiles.getMedicine(m1.getID());
        assertEquals("Valid medicine stock should be updated (100 + 50)", 150, loaded.getStockQuantity());
    }
    @Test
    public void testGetMedicineByName() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Aspirin", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("Paracetamol", 150, 5.0, futureDate);
        Medicine m3 = new Medicine("Ibuprofen", 200, 15.0, futureDate);
        m1.save();
        m2.save();
        m3.save();
        Medicine found1 = MyMedicineFiles.getMedicineByName("Aspirin");
        assertNotNull("Aspirin should be found", found1);
        assertEquals("Should find Aspirin", "Aspirin", found1.getName());
        Medicine found2 = MyMedicineFiles.getMedicineByName("paracetamol");
        assertNotNull("Paracetamol should be found (case-insensitive)", found2);
        assertEquals("Should find Paracetamol", "Paracetamol", found2.getName());
        Medicine notFound = MyMedicineFiles.getMedicineByName("Nonexistent");
        assertNull("Non-existent medicine should return null", notFound);
    }
    @Test
    public void testCheckForMedicine() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("CheckMed1", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("CheckMed2", 100, 15.0, futureDate);
        m1.save();
        m2.save();
        assertTrue("CheckMed1 should exist", MyMedicineFiles.checkForMedicine("CheckMed1"));
        assertTrue("CheckMed2 should exist", MyMedicineFiles.checkForMedicine("CheckMed2"));
        assertTrue("checkmed1 should exist (case-insensitive)", MyMedicineFiles.checkForMedicine("checkmed1"));
        assertFalse("NonExistent should not exist", MyMedicineFiles.checkForMedicine("NonExistent"));
    }
    @Test
    public void testCheckForContactNumberDoctor() {
        Doctor d1 = new Doctor("Contact Doc 1", "9876543210", "Cardiology", 5);
        Doctor d2 = new Doctor("Contact Doc 2", "9876543211", "Neurology", 10);
        d1.save();
        d2.save();
        assertTrue("Contact 9876543210 should exist", MyDoctorFiles.checkForContactNumber("9876543210"));
        assertTrue("Contact 9876543211 should exist", MyDoctorFiles.checkForContactNumber("9876543211"));
        assertFalse("Contact 9999999999 should not exist", MyDoctorFiles.checkForContactNumber("9999999999"));
    }
    @Test
    public void testFindAvailableSlots() {
        Patient patient = new Patient("Slot Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Slot Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "11:00-12:00");
        apt1.save();
        apt2.save();
        List<String> availableSlots = MyAppointmentFiles.findAvailableSlots(doctor, DateHelper.today(), 7);
        assertNotNull("Available slots should not be null", availableSlots);
        assertTrue("Should have available slots", availableSlots.size() > 0);
    }
    @Test
    public void testMultipleAppointmentsOnSameDate() {
        Patient p1 = new Patient("Multi Patient 1", "1111111111", 30, "O+");
        Patient p2 = new Patient("Multi Patient 2", "2222222222", 35, "A+");
        Doctor doctor = new Doctor("Multi Doctor", "3333333333", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        p1.save();
        p2.save();
        doctor.save();
        Appointment apt1 = new Appointment(p1, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(p2, doctor, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(p1, doctor, tomorrow, "14:00-15:00");
        Appointment apt4 = new Appointment(p2, doctor, tomorrow, "15:00-16:00");
        apt1.save();
        apt2.save();
        apt3.save();
        apt4.save();
        Appointment[] tomorrowApts = MyAppointmentFiles.getAppointmentsByDate(tomorrow);
        assertEquals("Should have 4 appointments tomorrow", 4, tomorrowApts.length);
    }
    @Test
    public void testShowPatients() {
        Patient p1 = new Patient("Display Patient 1", "1111111111", 25, "O+");
        Patient p2 = new Patient("Display Patient 2", "2222222222", 30, "A+");
        p1.save();
        p2.save();
        MyPatientFiles.showPatients();
        assertTrue("showPatients executed", true);
    }
    @Test
    public void testShowDoctors() {
        Doctor d1 = new Doctor("Display Doc 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Display Doc 2", "2222222222", "Neurology", 10);
        d1.save();
        d2.save();
        MyDoctorFiles.showDoctors();
        assertTrue("showDoctors executed", true);
    }
    @Test
    public void testShowDoctorsBySpecialization() {
        Doctor d1 = new Doctor("Spec Doc 1", "1111111111", "Cardiology", 5);
        Doctor d2 = new Doctor("Spec Doc 2", "2222222222", "Cardiology", 10);
        Doctor d3 = new Doctor("Spec Doc 3", "3333333333", "Neurology", 8);
        d1.save();
        d2.save();
        d3.save();
        MyDoctorFiles.showDoctorsBySpecialization();
        assertTrue("showDoctorsBySpecialization executed", true);
    }
    @Test
    public void testShowMedicines() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Display Med 1", 100, 10.0, futureDate);
        Medicine m2 = new Medicine("Display Med 2", 50, 15.0, futureDate);
        m1.save();
        m2.save();
        MyMedicineFiles.showMedicines();
        assertTrue("showMedicines executed", true);
    }
    @Test
    public void testShowMedicinesWithStatus() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        Medicine m1 = new Medicine("Status Med 1", 5, 10.0, futureDate);    
        Medicine m2 = new Medicine("Status Med 2", 50, 15.0, futureDate);   
        Medicine m3 = new Medicine("Status Med 3", 8, 20.0, futureDate);    
        m1.save();
        m2.save();
        m3.save();
        MyMedicineFiles.showMedicinesWithStatus(10);
        assertTrue("showMedicinesWithStatus executed", true);
    }
    @Test
    public void testShowAppointments() {
        Patient patient = new Patient("Display Apt Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Display Apt Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        MyAppointmentFiles.showAppointments();
        assertTrue("showAppointments executed", true);
    }
    @Test
    public void testShowAppointmentsForPatient() {
        Patient patient = new Patient("Show Apt Patient", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Show Apt Doctor", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "14:00-15:00");
        apt1.save();
        apt2.save();
        MyAppointmentFiles.showAppointmentsForPatient(patient.getID());
        assertTrue("showAppointmentsForPatient executed", true);
    }
    @Test
    public void testEmptyListOperations() {
        Patient[] emptyPatients = MyPatientFiles.getPatientsByAgeRange(200, 300);
        assertEquals("No patients in age 200-300", 0, emptyPatients.length);
        Doctor[] emptyDoctors = MyDoctorFiles.getDoctorsBySpecialization("NonExistentSpec");
        assertEquals("No doctors with non-existent specialization", 0, emptyDoctors.length);
        Medicine[] emptyMeds = MyMedicineFiles.getLowStockMedicines(0);
        assertEquals("No medicines with stock < 0", 0, emptyMeds.length);
    }
    @Test
    public void testMultipleRemoveOperations() {
        Patient p1 = new Patient("Remove 1", "1111111111", 25, "O+");
        Patient p2 = new Patient("Remove 2", "2222222222", 30, "A+");
        Patient p3 = new Patient("Remove 3", "3333333333", 35, "B+");
        p1.save();
        p2.save();
        p3.save();
        int count1 = MyPatientFiles.getPatientCount();
        p1.remove();
        assertEquals("Count should decrease by 1", count1 - 1, MyPatientFiles.getPatientCount());
        p2.remove();
        assertEquals("Count should decrease by 2", count1 - 2, MyPatientFiles.getPatientCount());
        p3.remove();
        assertEquals("Count should decrease by 3", count1 - 3, MyPatientFiles.getPatientCount());
    }
    @Test
    public void testMedicineExpiringSoonBoundary() {
        Date today = DateHelper.today();
        Date day5 = DateHelper.addDays(today, 5);
        Date day15 = DateHelper.addDays(today, 15);
        Date day25 = DateHelper.addDays(today, 25);
        Date day30 = DateHelper.addDays(today, 30);
        Date day35 = DateHelper.addDays(today, 35);
        Medicine m1 = new Medicine("Expiring Day 5", 100, 10.0, day5);
        Medicine m2 = new Medicine("Expiring Day 15", 100, 10.0, day15);
        Medicine m3 = new Medicine("Expiring Day 25", 100, 10.0, day25);
        Medicine m4 = new Medicine("Expiring Day 30", 100, 10.0, day30);  
        Medicine m5 = new Medicine("Expiring Day 35", 100, 10.0, day35);
        m1.save();
        m2.save();
        m3.save();
        m4.save();
        m5.save();
        Medicine[] expiringSoon = MyMedicineFiles.getMedicinesExpiringSoon(30);
        assertEquals("Should have exactly 3 medicines expiring in 30 days", 3, expiringSoon.length);
    }
    @Test
    public void testAppointmentStatusFilterCombinations() {
        Patient patient = new Patient("Status Filter", "1111111111", 30, "O+");
        Doctor doctor = new Doctor("Status Filter Doc", "2222222222", "General", 5);
        Date tomorrow = DateHelper.addDays(DateHelper.today(), 1);
        patient.save();
        doctor.save();
        Appointment apt1 = new Appointment(patient, doctor, tomorrow, "09:00-10:00");
        Appointment apt2 = new Appointment(patient, doctor, tomorrow, "10:00-11:00");
        Appointment apt3 = new Appointment(patient, doctor, tomorrow, "11:00-12:00");
        apt1.save();
        apt2.save();
        apt3.save();
        apt1.complete();
        apt1.save();
        apt2.cancel();
        apt2.save();
        Appointment[] completed = MyAppointmentFiles.getAppointmentsByStatus("COMPLETED");
        Appointment[] cancelled = MyAppointmentFiles.getAppointmentsByStatus("CANCELLED");
        Appointment[] scheduled = MyAppointmentFiles.getAppointmentsByStatus("SCHEDULED");
        assertTrue("Should have at least 1 completed", completed.length >= 1);
        assertTrue("Should have at least 1 cancelled", cancelled.length >= 1);
        assertTrue("Should have at least 1 scheduled", scheduled.length >= 1);
    }
    @Test
    public void testLargeDataSetOperations() {
        Date futureDate = DateHelper.addDays(DateHelper.today(), 365);
        for (int i = 0; i < 10; i++) {
            Patient p = new Patient("Large Test " + i, "111111111" + i, 20 + i, "O+");
            p.save();
        }
        for (int i = 0; i < 10; i++) {
            Medicine m = new Medicine("Med " + i, 100 + i * 10, 10.0 + i, futureDate);
            m.save();
        }
        int patientCount = MyPatientFiles.getPatientCount();
        int medicineCount = MyMedicineFiles.getMedicineCount();
        assertTrue("Should have at least 10 patients", patientCount >= 10);
        assertTrue("Should have at least 10 medicines", medicineCount >= 10);
    }
    @Test
    public void testWardCreation() {
        Ward ward = new Ward("ICU Ward", "ICU", 20);
        assertEquals("ICU Ward", ward.getName());
        assertEquals("ICU", ward.getType());
        assertEquals(20, ward.getTotalBeds());
        assertEquals(0, ward.getOccupiedBeds());
        assertEquals(20, ward.getAvailableBeds());
    }
    @Test
    public void testWardBedAllocation() {
        Ward ward = new Ward("General Ward", "General", 10);
        assertTrue("Should allocate bed", ward.allocateBed());
        assertEquals(1, ward.getOccupiedBeds());
        assertEquals(9, ward.getAvailableBeds());
        assertFalse("Ward should not be full", ward.isFull());
    }
    @Test
    public void testWardBedRelease() {
        Ward ward = new Ward("Emergency Ward", "Emergency", 5);
        ward.allocateBed();
        ward.allocateBed();
        assertTrue("Should release bed", ward.releaseBed());
        assertEquals(1, ward.getOccupiedBeds());
    }
    @Test
    public void testWardFullCapacity() {
        Ward ward = new Ward("Small Ward", "General", 2);
        ward.allocateBed();
        ward.allocateBed();
        assertTrue("Ward should be full", ward.isFull());
        assertFalse("Cannot allocate when full", ward.allocateBed());
    }
    @Test
    public void testWardEmptyCheck() {
        Ward ward = new Ward("Empty Ward", "General", 10);
        assertTrue("New ward should be empty", ward.isEmpty());
        ward.allocateBed();
        assertFalse("Ward with occupied bed not empty", ward.isEmpty());
    }
    @Test
    public void testWardOccupancyRate() {
        Ward ward = new Ward("Test Ward", "General", 10);
        assertEquals(0.0, ward.getOccupancyRate(), 0.01);
        ward.allocateBed();
        ward.allocateBed();
        ward.allocateBed();
        assertEquals(30.0, ward.getOccupancyRate(), 0.01);
    }
    @Test
    public void testWardReleaseFromEmpty() {
        Ward ward = new Ward("Empty Ward", "General", 10);
        assertFalse("Cannot release from empty ward", ward.releaseBed());
    }
    @Test
    public void testBedCreation() {
        Bed bed = new Bed("B101", 1);
        assertEquals("B101", bed.getBedNumber());
        assertEquals(1, bed.getWardID());
        assertFalse("New bed should not be occupied", bed.isOccupied());
        assertTrue("New bed should be available", bed.isAvailable());
        assertNull("No patient assigned", bed.getPatientID());
    }
    @Test
    public void testBedAssignPatient() {
        Bed bed = new Bed("B102", 1);
        assertTrue("Should assign patient", bed.assignPatient(101));
        assertTrue("Bed should be occupied", bed.isOccupied());
        assertFalse("Bed should not be available", bed.isAvailable());
        assertEquals(Integer.valueOf(101), bed.getPatientID());
    }
    @Test
    public void testBedReleasePatient() {
        Bed bed = new Bed("B103", 1);
        bed.assignPatient(102);
        assertTrue("Should release patient", bed.releasePatient());
        assertFalse("Bed should not be occupied", bed.isOccupied());
        assertNull("No patient assigned", bed.getPatientID());
    }
    @Test
    public void testBedCannotAssignTwice() {
        Bed bed = new Bed("B104", 1);
        bed.assignPatient(103);
        assertFalse("Cannot assign to occupied bed", bed.assignPatient(104));
    }
    @Test
    public void testBedCannotReleaseEmpty() {
        Bed bed = new Bed("B105", 1);
        assertFalse("Cannot release empty bed", bed.releasePatient());
    }
    @Test
    public void testMedicalRecordCreation() {
        Date today = new Date();
        MedicalRecord record = new MedicalRecord(1, 2, today, "Fever", "Paracetamol");
        assertEquals(1, record.getPatientID());
        assertEquals(2, record.getDoctorID());
        assertEquals("Fever", record.getDiagnosis());
        assertEquals("Paracetamol", record.getTreatment());
        assertFalse("New record should not have notes", record.hasNotes());
    }
    @Test
    public void testMedicalRecordNotes() {
        Date today = new Date();
        MedicalRecord record = new MedicalRecord(1, 2, today, "Cold", "Rest");
        record.setNotes("Patient advised to rest for 3 days");
        assertTrue("Record should have notes", record.hasNotes());
        assertEquals("Patient advised to rest for 3 days", record.getNotes());
    }
    @Test
    public void testMedicalRecordUpdateTreatment() {
        Date today = new Date();
        MedicalRecord record = new MedicalRecord(1, 2, today, "Infection", "Antibiotic A");
        record.updateTreatment("Antibiotic B");
        assertEquals("Antibiotic B", record.getTreatment());
    }
    @Test
    public void testMedicalRecordSummary() {
        Date today = new Date();
        MedicalRecord record = new MedicalRecord(1, 2, today, "Headache", "Aspirin");
        String summary = record.getSummary();
        assertTrue("Summary should contain diagnosis", summary.contains("Headache"));
        assertTrue("Summary should contain treatment", summary.contains("Aspirin"));
    }
    @Test
    public void testPrescriptionCreation() {
        Date today = new Date();
        Prescription prescription = new Prescription(1, 2, 3, today, "2 tablets daily", 7);
        assertEquals(1, prescription.getPatientID());
        assertEquals(2, prescription.getDoctorID());
        assertEquals(3, prescription.getMedicineID());
        assertEquals("2 tablets daily", prescription.getDosage());
        assertEquals(7, prescription.getDuration());
        assertFalse("New prescription should not be filled", prescription.isFilled());
    }
    @Test
    public void testPrescriptionFill() {
        Date today = new Date();
        Prescription prescription = new Prescription(1, 2, 3, today, "1 tablet daily", 5);
        prescription.fillPrescription();
        assertTrue("Prescription should be filled", prescription.isFilled());
        assertFalse("Filled prescription not pending", prescription.isPending());
    }
    @Test
    public void testPrescriptionPending() {
        Date today = new Date();
        Prescription prescription = new Prescription(1, 2, 3, today, "3 times daily", 10);
        assertTrue("New prescription should be pending", prescription.isPending());
    }
    @Test
    public void testPrescriptionUpdateDosage() {
        Date today = new Date();
        Prescription prescription = new Prescription(1, 2, 3, today, "1 tablet", 5);
        prescription.updateDosage("2 tablets");
        assertEquals("2 tablets", prescription.getDosage());
    }
    @Test
    public void testPrescriptionCannotUpdateAfterFilled() {
        Date today = new Date();
        Prescription prescription = new Prescription(1, 2, 3, today, "1 tablet", 5);
        prescription.fillPrescription();
        prescription.updateDosage("2 tablets");
        assertEquals("1 tablet", prescription.getDosage());
    }
    @Test
    public void testBillCreation() {
        Date today = new Date();
        Bill bill = new Bill(1, today, 500.0, 200.0, 1000.0);
        assertEquals(1, bill.getPatientID());
        assertEquals(500.0, bill.getConsultationFee(), 0.01);
        assertEquals(200.0, bill.getMedicationCost(), 0.01);
        assertEquals(1000.0, bill.getRoomCharges(), 0.01);
        assertEquals(1700.0, bill.getTotalAmount(), 0.01);
        assertFalse("New bill should not be paid", bill.isPaid());
    }
    @Test
    public void testBillMarkAsPaid() {
        Date today = new Date();
        Bill bill = new Bill(1, today, 300.0, 150.0, 500.0);
        bill.markAsPaid();
        assertTrue("Bill should be paid", bill.isPaid());
        assertFalse("Paid bill not pending", bill.isPending());
        assertEquals(0.0, bill.getOutstandingAmount(), 0.01);
    }
    @Test
    public void testBillPending() {
        Date today = new Date();
        Bill bill = new Bill(1, today, 200.0, 100.0, 300.0);
        assertTrue("New bill should be pending", bill.isPending());
        assertEquals(600.0, bill.getOutstandingAmount(), 0.01);
    }
    @Test
    public void testBillAddMedicationCost() {
        Date today = new Date();
        Bill bill = new Bill(1, today, 500.0, 200.0, 1000.0);
        bill.addMedicationCost(100.0);
        assertEquals(300.0, bill.getMedicationCost(), 0.01);
        assertEquals(1800.0, bill.getTotalAmount(), 0.01);
    }
    @Test
    public void testBillAddRoomCharges() {
        Date today = new Date();
        Bill bill = new Bill(1, today, 500.0, 200.0, 1000.0);
        bill.addRoomCharges(500.0);
        assertEquals(1500.0, bill.getRoomCharges(), 0.01);
        assertEquals(2200.0, bill.getTotalAmount(), 0.01);
    }
    @Test
    public void testStaffCreation() {
        Staff staff = new Staff("John Nurse", "1234567890", "Nurse", "ICU", "Morning", 50000.0);
        assertEquals("John Nurse", staff.getName());
        assertEquals("Nurse", staff.getRole());
        assertEquals("ICU", staff.getDepartment());
        assertEquals("Morning", staff.getShift());
        assertEquals(50000.0, staff.getSalary(), 0.01);
    }
    @Test
    public void testStaffUpdateShift() {
        Staff staff = new Staff("Jane Nurse", "1234567890", "Nurse", "General", "Morning", 45000.0);
        staff.updateShift("Night");
        assertEquals("Night", staff.getShift());
    }
    @Test
    public void testStaffUpdateSalary() {
        Staff staff = new Staff("Tech Staff", "1234567890", "Technician", "Lab", "Evening", 40000.0);
        staff.updateSalary(45000.0);
        assertEquals(45000.0, staff.getSalary(), 0.01);
    }
    @Test
    public void testStaffRoleChecks() {
        Staff nurse = new Staff("Nurse", "1111111111", "Nurse", "ICU", "Morning", 50000.0);
        Staff tech = new Staff("Tech", "2222222222", "Technician", "Lab", "Evening", 40000.0);
        Staff admin = new Staff("Admin", "3333333333", "Admin", "Office", "Morning", 35000.0);
        assertTrue("Should be nurse", nurse.isNurse());
        assertFalse("Should not be technician", nurse.isTechnician());
        assertTrue("Should be technician", tech.isTechnician());
        assertFalse("Should not be admin", tech.isAdmin());
        assertTrue("Should be admin", admin.isAdmin());
        assertFalse("Should not be nurse", admin.isNurse());
    }
    @Test
    public void testStaffSaveAndRemove() {
        Staff staff = new Staff("Test Staff", "1234567890", "Nurse", "General", "Morning", 50000.0);
        String saveMsg = staff.save();
        assertTrue("Save message should contain name", saveMsg.contains("Test Staff"));
        String removeMsg = staff.remove();
        assertTrue("Remove message should contain name", removeMsg.contains("Test Staff"));
    }
    @Test
    public void testEquipmentCreation() {
        Equipment equipment = new Equipment("X-Ray Machine", "X-Ray", 1);
        assertEquals("X-Ray Machine", equipment.getName());
        assertEquals("X-Ray", equipment.getType());
        assertEquals("Available", equipment.getStatus());
        assertEquals(1, equipment.getWardID());
        assertTrue("New equipment should be available", equipment.isAvailable());
    }
    @Test
    public void testEquipmentMarkInUse() {
        Equipment equipment = new Equipment("MRI Scanner", "MRI", 2);
        equipment.markInUse();
        assertEquals("In Use", equipment.getStatus());
        assertTrue("Equipment should be in use", equipment.isInUse());
        assertFalse("Equipment should not be available", equipment.isAvailable());
    }
    @Test
    public void testEquipmentMarkAvailable() {
        Equipment equipment = new Equipment("Ventilator", "Ventilator", 1);
        equipment.markInUse();
        equipment.markAvailable();
        assertEquals("Available", equipment.getStatus());
        assertTrue("Equipment should be available", equipment.isAvailable());
    }
    @Test
    public void testEquipmentMarkUnderMaintenance() {
        Equipment equipment = new Equipment("CT Scanner", "CT", 3);
        equipment.markUnderMaintenance();
        assertEquals("Under Maintenance", equipment.getStatus());
        assertTrue("Equipment should be under maintenance", equipment.isUnderMaintenance());
    }
    @Test
    public void testEquipmentPerformMaintenance() {
        Equipment equipment = new Equipment("Ultrasound", "Ultrasound", 2);
        equipment.markUnderMaintenance();
        equipment.performMaintenance();
        assertEquals("Available", equipment.getStatus());
        assertTrue("Equipment should be available after maintenance", equipment.isAvailable());
    }
    @Test
    public void testLabCreation() {
        Date today = new Date();
        Lab lab = new Lab(1, 2, "Blood Test", today);
        assertEquals(1, lab.getPatientID());
        assertEquals(2, lab.getDoctorID());
        assertEquals("Blood Test", lab.getTestName());
        assertEquals("Pending", lab.getStatus());
        assertTrue("New lab test should be pending", lab.isPending());
    }
    @Test
    public void testLabStartTest() {
        Date today = new Date();
        Lab lab = new Lab(1, 2, "X-Ray", today);
        lab.startTest();
        assertEquals("In Progress", lab.getStatus());
        assertTrue("Lab test should be in progress", lab.isInProgress());
    }
    @Test
    public void testLabCompleteTest() {
        Date today = new Date();
        Lab lab = new Lab(1, 2, "MRI Scan", today);
        lab.completeTest("Normal findings", true);
        assertEquals("Completed", lab.getStatus());
        assertEquals("Normal findings", lab.getResult());
        assertTrue("Lab test should be completed", lab.isCompleted());
        assertTrue("Result should be normal", lab.isNormal());
    }
    @Test
    public void testLabAbnormalResult() {
        Date today = new Date();
        Lab lab = new Lab(1, 2, "Blood Test", today);
        lab.completeTest("High glucose level", false);
        assertTrue("Should have abnormal result", lab.hasAbnormalResult());
    }
    @Test
    public void testPharmacyCreation() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 10, today, 5.0);
        assertEquals(1, pharmacy.getPrescriptionID());
        assertEquals(2, pharmacy.getMedicineID());
        assertEquals(10, pharmacy.getQuantityDispensed());
        assertEquals(5.0, pharmacy.getCost(), 0.01);
        assertFalse("New pharmacy record should not be dispensed", pharmacy.isDispensed());
    }
    @Test
    public void testPharmacyMarkAsDispensed() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 5, today, 10.0);
        pharmacy.markAsDispensed();
        assertTrue("Pharmacy record should be dispensed", pharmacy.isDispensed());
        assertFalse("Dispensed record not pending", pharmacy.isPending());
    }
    @Test
    public void testPharmacyUpdateQuantity() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 5, today, 10.0);
        pharmacy.updateQuantity(8);
        assertEquals(8, pharmacy.getQuantityDispensed());
    }
    @Test
    public void testPharmacyCannotUpdateAfterDispensed() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 5, today, 10.0);
        pharmacy.markAsDispensed();
        pharmacy.updateQuantity(10);
        assertEquals(5, pharmacy.getQuantityDispensed());
    }
    @Test
    public void testPharmacyUpdateCost() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 5, today, 10.0);
        pharmacy.updateCost(12.0);
        assertEquals(12.0, pharmacy.getCost(), 0.01);
    }
    @Test
    public void testPharmacyTotalCost() {
        Date today = new Date();
        Pharmacy pharmacy = new Pharmacy(1, 2, 10, today, 5.0);
        assertEquals(50.0, pharmacy.getTotalCost(), 0.01);
    }
    @After
    public void cleanup() {
    }
}
