package edu.yeditepe.comp301.vehicle.exception;

public class PartsServiceUnavailableException extends RuntimeException {
    public PartsServiceUnavailableException(String message) {
        super(message);
    }
}