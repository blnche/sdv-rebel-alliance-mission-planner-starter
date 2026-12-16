package com.supdevinci.rebelalliancemissionplanner.exception;

public class ShipAlreadyEngagedException extends MissionException {
    public ShipAlreadyEngagedException(String shipName, String missionName) {
        super("Ship " + shipName + " is already engaged on mission '" + missionName + "'");
    }
}
