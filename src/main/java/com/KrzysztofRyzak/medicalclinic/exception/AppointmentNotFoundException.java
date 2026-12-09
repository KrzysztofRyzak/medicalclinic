package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class AppointmentNotFoundException extends MedicalClinicException {

    public AppointmentNotFoundException(Long id) {
        super("Appointment not found with id: " + id, HttpStatus.NOT_FOUND);
    }
}
