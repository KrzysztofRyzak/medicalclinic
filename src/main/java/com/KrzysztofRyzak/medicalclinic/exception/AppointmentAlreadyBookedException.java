package com.KrzysztofRyzak.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class AppointmentAlreadyBookedException extends MedicalClinicException {

    public AppointmentAlreadyBookedException(Long appointmentId) {
        super("Appointment is already booked with id: "
                + appointmentId, HttpStatus.CONFLICT);
    }
}
