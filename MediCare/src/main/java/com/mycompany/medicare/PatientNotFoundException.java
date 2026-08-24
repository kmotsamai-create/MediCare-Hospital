
package com.mycompany.medicare;

    /**
 * Thrown when a search, update, or delete operation references
 * a Patient ID that does not exist in the system.
 */
public class PatientNotFoundException extends Exception {
    public PatientNotFoundException(String message) {
        super(message);
    }
}

