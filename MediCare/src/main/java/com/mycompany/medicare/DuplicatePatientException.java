package com.mycompany.medicare;


    /**
 * Thrown when attempting to register a patient with a Patient ID
 * that already exists in the system.
 */
public class DuplicatePatientException extends Exception {
    public DuplicatePatientException(String message) {
        super(message);
    }
}

