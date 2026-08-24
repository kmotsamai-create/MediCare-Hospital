package com.mycompany.medicare;


import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single hospital ward containing 20 beds arranged
 * in a 4 x 5 layout (4 rows, 5 columns): B01 - B20.
 */
public class Ward {

    public static final int ROWS = 4;
    public static final int COLUMNS = 5;
    public static final int TOTAL_BEDS = ROWS * COLUMNS;

    private Bed[][] beds;

    public Ward() {
        beds = new Bed[ROWS][COLUMNS];
        int bedCounter = 1;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                // Format bed number as B01, B02, ... B20
                String bedNumber = String.format("B%02d", bedCounter);
                beds[row][col] = new Bed(bedNumber);
                bedCounter++;
            }
        }
    }

    /**
     * Finds a Bed object by its bed number (e.g. "B07"). Returns null if not found.
     */
    private Bed findBed(String bedNumber) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (beds[row][col].getBedNumber().equalsIgnoreCase(bedNumber)) {
                    return beds[row][col];
                }
            }
        }
        return null;
    }

    /**
     * Finds and returns the first available (free) bed, or null if the ward is full.
     */
    public Bed findFirstAvailableBed() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (!beds[row][col].isOccupied()) {
                    return beds[row][col];
                }
            }
        }
        return null;
    }

    /**
     * Allocates the first available bed to the given patient ID.
     * Throws BedNotAvailableException if the ward is full.
     */
    public Bed allocateBed(String patientId) throws BedNotAvailableException {
        Bed bed = findFirstAvailableBed();
        if (bed == null) {
            throw new BedNotAvailableException("No beds are available in the ward.");
        }
        bed.occupy(patientId);
        return bed;
    }

    /**
     * Releases the bed occupied by the given patient ID.
     * Throws BedNotAvailableException if that patient does not occupy any bed.
     */
    public void releaseBedByPatientId(String patientId) throws BedNotAvailableException {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                Bed bed = beds[row][col];
                if (bed.isOccupied() && bed.getPatientId().equalsIgnoreCase(patientId)) {
                    bed.release();
                    return;
                }
            }
        }
        throw new BedNotAvailableException("No bed is currently allocated to patient " + patientId);
    }

    /**
     * Returns true if the given bed number exists and is occupied.
     */
    public boolean isBedOccupied(String bedNumber) {
        Bed bed = findBed(bedNumber);
        return bed != null && bed.isOccupied();
    }

    public int countOccupiedBeds() {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (beds[row][col].isOccupied()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int countAvailableBeds() {
        return TOTAL_BEDS - countOccupiedBeds();
    }

    public double occupancyPercentage() {
        return (countOccupiedBeds() * 100.0) / TOTAL_BEDS;
    }

    public List<Bed> getAvailableBeds() {
        List<Bed> available = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (!beds[row][col].isOccupied()) {
                    available.add(beds[row][col]);
                }
            }
        }
        return available;
    }

    public List<Bed> getOccupiedBeds() {
        List<Bed> occupied = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                if (beds[row][col].isOccupied()) {
                    occupied.add(beds[row][col]);
                }
            }
        }
        return occupied;
    }

    /**
     * Displays the full 4 x 5 ward layout, showing each bed's status.
     */
    public void displayWardLayout() {
        System.out.println("\n--- Ward Layout (4 x 5) ---");
        for (int row = 0; row < ROWS; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < COLUMNS; col++) {
                Bed bed = beds[row][col];
                String status = bed.isOccupied() ? "[X]" : "[ ]";
                line.append(bed.getBedNumber()).append(status).append("  ");
            }
            System.out.println(line.toString());
        }
        System.out.println("[ ] = Available   [X] = Occupied\n");
    }
}

