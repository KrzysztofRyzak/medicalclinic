package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class UserHasPatientException extends MedicalClinicException {

    public UserHasPatientException(String email) {
        super("User has an assigned patient: " + email, HttpStatus.CONFLICT);
    }
}
