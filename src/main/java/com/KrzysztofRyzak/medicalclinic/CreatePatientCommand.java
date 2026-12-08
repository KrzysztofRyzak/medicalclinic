package com.KrzysztofRyzak.medicalclinic;

import java.time.LocalDate;

public record CreatePatientCommand(
        Long userId,
        String idCardNo,
        LocalDate birthday
) {
}
