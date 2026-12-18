package com.supdevinci.rebelalliancemissionplanner.exception;

public class StorageException extends MissionException {
    public StorageException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
