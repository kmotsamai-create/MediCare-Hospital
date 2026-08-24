
package com.mycompany.medicare;



    /**
 * Thrown when a bed cannot be allocated - either because a specific bed
 * is already occupied, or because no beds are available at all.
 */
public class BedNotAvailableException extends Exception {
    public BedNotAvailableException(String message) {
        super(message);
    }
}

