
package com.mycompany.medicare;
import java.util.List;
import java.util.Scanner;


public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalService service = new HospitalService();

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("==================================================");
        System.out.println("  MediCare Hospital - Patient Admission System");
        System.out.println("==================================================");

        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    searchPatient();
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    displayAllPatients();
                    break;
                case 6:
                    allocateBed();
                    break;
                case 7:
                    releaseBed();
                    break;
                case 8:
                    service.getWard().displayWardLayout();
                    break;
                case 9:
                    displayBedList(service.getWard().getAvailableBeds(), "Available Beds");
                    break;
                case 10:
                    displayBedList(service.getWard().getOccupiedBeds(), "Occupied Beds");
                    break;
                case 11:
                    displayWardReport();
                    break;
                case 12:
                    sortPatients();
                    break;
                case 0:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println(" 1.  Register a new patient");
        System.out.println(" 2.  Search for a patient");
        System.out.println(" 3.  Update patient details");
        System.out.println(" 4.  Delete a patient");
        System.out.println(" 5.  Display all patients");
        System.out.println(" 6.  Allocate a bed to an inpatient");
        System.out.println(" 7.  Release a bed (discharge patient)");
        System.out.println(" 8.  Display ward layout");
        System.out.println(" 9.  Display available beds");
        System.out.println("10.  Display occupied beds");
        System.out.println("11.  Display ward report");
        System.out.println("12.  Sort patients (surname / ID)");
        System.out.println(" 0.  Exit");
        System.out.println("----------------------------------------------");
    }

    // ---------------------------------------------------------------
    // Patient Management
    // ---------------------------------------------------------------

    private static void registerPatient() {
        System.out.println("\n--- Register New Patient ---");
        String id = readLine("Patient ID: ");
        String firstName = readLine("First Name: ");
        String lastName = readLine("Last Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender: ");
        String condition = readLine("Medical Condition: ");
        PatientCategory category = readCategory();

        try {
            service.registerPatient(id, firstName, lastName, age, gender, condition, category);
            System.out.println("Patient registered successfully.");
        } catch (DuplicatePatientException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        System.out.println("\n--- Search Patient ---");
        String id = readLine("Enter Patient ID: ");
        try {
            Patient patient = service.searchPatient(id);
            System.out.println();
            patient.displayDetails();
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updatePatient() {
        System.out.println("\n--- Update Patient Details ---");
        String id = readLine("Enter Patient ID to update: ");
        try {
            Patient existing = service.searchPatient(id);
            System.out.println("Current details:");
            existing.displayDetails();

            System.out.println("\nEnter new details:");
            String firstName = readLine("First Name: ");
            String lastName = readLine("Last Name: ");
            int age = readInt("Age: ");
            String gender = readLine("Gender: ");
            String condition = readLine("Medical Condition: ");

            service.updatePatient(id, firstName, lastName, age, gender, condition);
            System.out.println("Patient updated successfully.");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deletePatient() {
        System.out.println("\n--- Delete Patient ---");
        String id = readLine("Enter Patient ID to delete: ");
        try {
            service.deletePatient(id);
            System.out.println("Patient deleted successfully.");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayAllPatients() {
        System.out.println("\n--- All Registered Patients ---");
        List<Patient> patients = service.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : patients) {
            System.out.println();
            p.displayDetails();
        }
    }

    // ---------------------------------------------------------------
    // Bed Management
    // ---------------------------------------------------------------

    private static void allocateBed() {
        System.out.println("\n--- Allocate Bed ---");
        String id = readLine("Enter Patient ID: ");
        try {
            Bed bed = service.allocateBed(id);
            System.out.println("Bed " + bed.getBedNumber() + " allocated to patient " + id + ".");
        } catch (PatientNotFoundException | BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void releaseBed() {
        System.out.println("\n--- Release Bed (Discharge) ---");
        String id = readLine("Enter Patient ID: ");
        try {
            service.releaseBed(id);
            System.out.println("Bed released for patient " + id + ".");
        } catch (PatientNotFoundException | BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void displayBedList(List<Bed> beds, String title) {
        System.out.println("\n--- " + title + " ---");
        if (beds.isEmpty()) {
            System.out.println("None.");
            return;
        }
        for (Bed b : beds) {
            System.out.println(b);
        }
    }

    // ---------------------------------------------------------------
    // Reports
    // ---------------------------------------------------------------

    private static void displayWardReport() {
        System.out.println("\n===== Ward Report =====");
        System.out.println("Total registered patients : " + service.getTotalRegisteredPatients());
        System.out.println("Total occupied beds        : " + service.getTotalOccupiedBeds());
        System.out.println("Total available beds       : " + service.getWard().countAvailableBeds());
        System.out.printf ("Ward occupancy percentage   : %.1f%%%n", service.getWardOccupancyPercentage());
        System.out.println("========================");
    }

    private static void sortPatients() {
        System.out.println("\n--- Sort Patients ---");
        System.out.println("1. Sort by Surname");
        System.out.println("2. Sort by Patient ID");
        int choice = readInt("Enter your choice: ");

        List<Patient> sorted;
        if (choice == 1) {
            sorted = service.sortBySurname();
        } else if (choice == 2) {
            sorted = service.sortByPatientId();
        } else {
            System.out.println("Invalid choice.");
            return;
        }

        if (sorted.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        for (Patient p : sorted) {
            System.out.println(p);
        }
    }

    // ---------------------------------------------------------------
    // Input helpers
    // ---------------------------------------------------------------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static PatientCategory readCategory() {
        while (true) {
            System.out.println("Patient Category: 1. Inpatient  2. Outpatient  3. Emergency");
            int choice = readInt("Choose category: ");
            switch (choice) {
                case 1:
                    return PatientCategory.INPATIENT;
                case 2:
                    return PatientCategory.OUTPATIENT;
                case 3:
                    return PatientCategory.EMERGENCY;
                default:
                    System.out.println("Invalid choice, please select 1, 2, or 3.");
            }
        }
    }
}