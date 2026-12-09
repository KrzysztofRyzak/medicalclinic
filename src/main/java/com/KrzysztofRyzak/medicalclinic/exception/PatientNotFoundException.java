package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class PatientNotFoundException extends MedicalClinicException {

    public PatientNotFoundException(String email) {
        super("Patient not found with email: " + email, HttpStatus.NOT_FOUND);
    }

    public PatientNotFoundException(Long id) {
        super("Patient not found with id: " + id, HttpStatus.NOT_FOUND);
    }
}
