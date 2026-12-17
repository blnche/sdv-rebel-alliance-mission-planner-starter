package com.supdevinci.rebelalliancemissionplanner.exception;

public class TooManyMissionsException extends MissionException {
    public TooManyMissionsException() {
        super("There are already 4 ongoing missions.");
    }
}
