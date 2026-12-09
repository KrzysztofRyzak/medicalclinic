package com.KrzysztofRyzak.medicalclinic.command;

import java.time.LocalDateTime;

public record UpdateAppointmentCommand(
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
