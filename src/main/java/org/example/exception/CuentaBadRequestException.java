package org.example.exception;

public class CuentaBadRequestException extends RuntimeException {
    public CuentaBadRequestException(String message) {
        super(message);
    }
}
