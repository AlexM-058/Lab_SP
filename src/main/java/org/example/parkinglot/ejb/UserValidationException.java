package org.example.parkinglot.ejb;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class UserValidationException extends Exception {
    public UserValidationException(String message) {
        super(message);
    }
}
