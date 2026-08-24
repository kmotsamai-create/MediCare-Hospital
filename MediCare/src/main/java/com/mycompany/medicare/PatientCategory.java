/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.medicare;

    
  //Enum representing the category a patient falls under.
 // Only INPATIENT patients may be allocated a hospital bed.
 
public enum PatientCategory {
    INPATIENT,
    OUTPATIENT,
    EMERGENCY;

    /**
     * Friendly display name for menus/reports.
     */
    @Override
    public String toString() {
        return switch (this) {
            case INPATIENT -> "Inpatient";
            case OUTPATIENT -> "Outpatient";
            case EMERGENCY -> "Emergency";
            default -> super.toString();
        };
    }
}

