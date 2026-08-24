
package com.mycompany.medicare;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Core service class that manages patient records and the hospital ward.
 * Holds the single source of truth: the list of patients and the Ward object.
 */
public class HospitalService {

    private static final String WARD_NUMBER = "W1"; // single ward, as per assumptions

    private List<Patient> patients;
    private Ward ward;

    public HospitalService() {
        patients = new ArrayList<>();
        ward = new Ward();
    }

    // ---------------------------------------------------------------
    // Feature 1: Patient Management
    // ---------------------------------------------------------------

    /**
     * Registers a new patient. If the category is INPATIENT, an Inpatient
     * object is created (bed is NOT allocated automatically - use allocateBed()).
     *
     * @throws DuplicatePatientException if the Patient ID already exists.
     */
    public Patient registerPatient(String patientId, String firstName, String lastName, int age,
                                    String gender, String medicalCondition, PatientCategory category)
            throws DuplicatePatientException {

        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be empty.");
        }
        if (findPatientById(patientId) != null) {
            throw new DuplicatePatientException("A patient with ID " + patientId + " already exists.");
        }

        Patient patient;
        if (category == PatientCategory.INPATIENT) {
            // bedNumber starts as "Unassigned" until allocateBed() is called
            patient = new Inpatient(patientId, firstName, lastName, age, gender,
                    medicalCondition, WARD_NUMBER, "Unassigned");
        } else {
            patient = new Patient(patientId, firstName, lastName, age, gender, medicalCondition, category);
        }

        patients.add(patient);
        return patient;
    }

    /**
     * Searches for a patient by their Patient ID.
     * @throws PatientNotFoundException if no such patient exists.
     */
    public Patient searchPatient(String patientId) throws PatientNotFoundException {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            throw new PatientNotFoundException("No patient found with ID " + patientId);
        }
        return patient;
    }

    /**
     * Updates the editable details of an existing patient
     * (first name, last name, age, gender, medical condition).
     * Patient ID and category are NOT changed by this method.
     *
     * @throws PatientNotFoundException if no such patient exists.
     */
    public void updatePatient(String patientId, String firstName, String lastName,
                               int age, String gender, String medicalCondition)
            throws PatientNotFoundException {

        Patient patient = searchPatient(patientId);
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setMedicalCondition(medicalCondition);
    }

    /**
     * Deletes a patient from the system. If the patient is an Inpatient
     * currently occupying a bed, that bed is released automatically.
     *
     * @throws PatientNotFoundException if no such patient exists.
     */
    public void deletePatient(String patientId) throws PatientNotFoundException {
        Patient patient = searchPatient(patientId);

        if (patient instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) patient;
            if (!"Unassigned".equalsIgnoreCase(inpatient.getBedNumber())) {
                try {
                    ward.releaseBedByPatientId(patientId);
                } catch (BedNotAvailableException e) {
                    // Bed was already inconsistent - ignore, we're deleting the patient anyway
                }
            }
        }
        patients.remove(patient);
    }

    public List<Patient> getAllPatients() {
        return patients;
    }

    private Patient findPatientById(String patientId) {
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId)) {
                return p;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------
    // Feature 2: Bed Management
    // ---------------------------------------------------------------

    /**
     * Allocates the next available bed to an Inpatient.
     *
     * @throws PatientNotFoundException if the patient doesn't exist.
     * @throws BedNotAvailableException if the patient is not an Inpatient,
     *         already has a bed, or no beds are available.
     */
    public Bed allocateBed(String patientId) throws PatientNotFoundException, BedNotAvailableException {
        Patient patient = searchPatient(patientId);

        if (!(patient instanceof Inpatient)) {
            throw new BedNotAvailableException("Only Inpatients may be allocated a hospital bed.");
        }

        Inpatient inpatient = (Inpatient) patient;
        if (!"Unassigned".equalsIgnoreCase(inpatient.getBedNumber())) {
            throw new BedNotAvailableException("Patient " + patientId + " already occupies bed "
                    + inpatient.getBedNumber());
        }

        Bed bed = ward.allocateBed(patientId);
        inpatient.setBedNumber(bed.getBedNumber());
        return bed;
    }

    /**
     * Releases the bed occupied by the given patient (e.g. on discharge).
     *
     * @throws PatientNotFoundException if the patient doesn't exist.
     * @throws BedNotAvailableException if the patient is not an Inpatient or has no bed.
     */
    public void releaseBed(String patientId) throws PatientNotFoundException, BedNotAvailableException {
        Patient patient = searchPatient(patientId);

        if (!(patient instanceof Inpatient)) {
            throw new BedNotAvailableException("Patient " + patientId + " is not an Inpatient.");
        }

        Inpatient inpatient = (Inpatient) patient;
        ward.releaseBedByPatientId(patientId);
        inpatient.setBedNumber("Unassigned");
    }

    public Ward getWard() {
        return ward;
    }

    // ---------------------------------------------------------------
    // Feature 3: Reports
    // ---------------------------------------------------------------

    public int getTotalRegisteredPatients() {
        return patients.size();
    }

    public int getTotalOccupiedBeds() {
        return ward.countOccupiedBeds();
    }

    public double getWardOccupancyPercentage() {
        return ward.occupancyPercentage();
    }

    // ---------------------------------------------------------------
    // Sorting (used by console menu / JUnit tests)
    // ---------------------------------------------------------------

    /**
     * Returns a NEW list of patients sorted by surname (last name), ascending.
     */
    public List<Patient> sortBySurname() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }

    /**
     * Returns a NEW list of patients sorted by Patient ID, ascending.
     */
    public List<Patient> sortByPatientId() {
        List<Patient> sorted = new ArrayList<>(patients);
        sorted.sort(Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
        return sorted;
    }
}
