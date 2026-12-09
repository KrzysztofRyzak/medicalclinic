package com.KrzysztofRyzak.medicalclinic.command;

import java.time.LocalDate;

public record CreatePatientCommand(
        Long userId,
        String idCardNo,
        LocalDate birthday
) {
}
