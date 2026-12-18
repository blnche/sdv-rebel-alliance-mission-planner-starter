package com.supdevinci.rebelalliancemissionplanner.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrors {

    private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);

    @ExceptionHandler(CrewTooLargeException.class)
    public ProblemDetail crewTooLarge(CrewTooLargeException e) {
        log.warn("Crew too large: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        log.warn("Not found: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ShipAlreadyEngagedException.class)
    public ProblemDetail shipAlreadyEngaged(ShipAlreadyEngagedException e) {
        log.warn("Ship conflict: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(MissionAlreadyCompletedException.class)
    public ProblemDetail missionAlreadyCompleted(MissionAlreadyCompletedException e) {
        log.warn("The mission is already completed: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(TooManyMissionsException.class)
    public ProblemDetail tooManyMissions(TooManyMissionsException e) {
        log.warn("Too many missions: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(SwapiUnavailableException.class)
    public ProblemDetail swapiUnavailable(SwapiUnavailableException e) {
        log.error("SWAPI unavailable: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Service temporarily unavailable");
    }

    @ExceptionHandler(MissionException.class)
    public ProblemDetail missionError(MissionException e) {
        log.error("Unexpected mission error: {}", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }
}
