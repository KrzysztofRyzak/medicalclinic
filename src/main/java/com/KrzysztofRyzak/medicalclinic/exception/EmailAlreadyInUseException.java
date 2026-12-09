package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class EmailAlreadyInUseException extends MedicalClinicException {

    public EmailAlreadyInUseException(String email) {
        super("Email already in use: " + email, HttpStatus.CONFLICT);
    }
}
