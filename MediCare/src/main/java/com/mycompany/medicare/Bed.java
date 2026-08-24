
package com.mycompany.medicare;


    /**
 * Represents a single hospital bed within the ward.
 */
public class Bed {

    private String bedNumber;   // e.g. "B01"
    private boolean occupied;
    private String patientId;   // ID of patient occupying the bed, null if free

    public Bed(String bedNumber) {
        this.bedNumber = bedNumber;
        this.occupied = false;
        this.patientId = null;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getPatientId() {
        return patientId;
    }

    /**
     * Allocates this bed to a given patient.
     */
    public void occupy(String patientId) {
        this.occupied = true;
        this.patientId = patientId;
    }

    /**
     * Releases this bed, making it available again.
     */
    public void release() {
        this.occupied = false;
        this.patientId = null;
    }

    @Override
    public String toString() {
        return occupied ? bedNumber + "(occupied)" : bedNumber + "(free)";
    }
}

