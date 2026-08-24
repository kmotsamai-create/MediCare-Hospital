
package com.mycompany.medicare;


    /**
 * Represents an Inpatient - a patient who has been allocated a hospital bed.
 * Inherits from Patient and adds ward/bed information.
 */
public class Inpatient extends Patient {

    private String wardNumber;
    private String bedNumber;

    public Inpatient(String patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition, String wardNumber, String bedNumber) {
        // Inpatients are always PatientCategory.INPATIENT
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    public String getWardNumber() {
        return wardNumber;
    }

    public void setWardNumber(String wardNumber) {
        this.wardNumber = wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    /**
     * Overrides displayDetails() to also print ward and bed information.
     */
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + wardNumber);
        System.out.println("Bed Number       : " + bedNumber);
    }

    @Override
    public String toString() {
        return super.toString() + " [Bed " + bedNumber + "]";
    }
}

