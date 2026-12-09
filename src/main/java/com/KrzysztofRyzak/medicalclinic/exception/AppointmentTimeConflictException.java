package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class AppointmentTimeConflictException extends MedicalClinicException {

    public AppointmentTimeConflictException(Long doctorId) {
        super("Appointment time conflicts with an existing appointment for doctor with id: "
                + doctorId, HttpStatus.CONFLICT);
    }
}
