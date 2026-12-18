package com.supdevinci.rebelalliancemissionplanner.exception;

public class SwapiUnavailableException extends MissionException {
    public SwapiUnavailableException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
