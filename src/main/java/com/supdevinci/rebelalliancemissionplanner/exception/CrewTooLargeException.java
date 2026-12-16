package com.supdevinci.rebelalliancemissionplanner.exception;

public class CrewTooLargeException extends MissionException {
    public CrewTooLargeException(String shipName, int maxCrew, int crewSize) {
        super("Ship " + shipName + " accepts at most " + maxCrew
                + " crew members (1 pilot + passengers), got " + crewSize);
    }
}
