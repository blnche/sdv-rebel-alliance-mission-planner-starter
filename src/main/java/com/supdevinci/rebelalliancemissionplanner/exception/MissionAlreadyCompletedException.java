package com.supdevinci.rebelalliancemissionplanner.exception;

public class MissionAlreadyCompletedException extends MissionException {
    public MissionAlreadyCompletedException(int id) {
        super("Mission with id " + id + " is already completed");
    }
}
