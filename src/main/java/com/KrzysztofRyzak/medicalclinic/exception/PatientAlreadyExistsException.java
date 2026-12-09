package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class PatientAlreadyExistsException extends MedicalClinicException {
    public PatientAlreadyExistsException(Long userId) {
            super("Patient already exists for user with id: " + userId, HttpStatus.CONFLICT);
    }
}
