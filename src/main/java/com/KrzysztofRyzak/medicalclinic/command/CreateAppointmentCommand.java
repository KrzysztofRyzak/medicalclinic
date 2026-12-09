package com.KrzysztofRyzak.medicalclinic.command;

import java.time.LocalDateTime;

public record CreateAppointmentCommand(
        Long doctorId,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
