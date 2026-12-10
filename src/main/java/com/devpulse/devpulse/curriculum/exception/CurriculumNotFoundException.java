package com.devpulse.devpulse.curriculum.exception;

public class CurriculumNotFoundException extends RuntimeException {
    public CurriculumNotFoundException(String message) {
        super(message);
    }
}