package org.example.parkinglot.ejb;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class CarValidationException extends Exception {
    public CarValidationException(String message) { super(message); }
}
