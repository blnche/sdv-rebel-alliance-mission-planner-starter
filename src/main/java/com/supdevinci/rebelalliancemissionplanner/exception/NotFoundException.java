package com.supdevinci.rebelalliancemissionplanner.exception;

public class NotFoundException extends MissionException {
    public NotFoundException(String type, int id) {
        super(type + " with id " + id + " does not exist in the catalogue");
    }
}
