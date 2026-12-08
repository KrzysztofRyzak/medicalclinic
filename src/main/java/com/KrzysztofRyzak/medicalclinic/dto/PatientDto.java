package com.KrzysztofRyzak.medicalclinic.dto;

import java.time.LocalDate;

public record PatientDto(
        Long id,
        Long userId,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        LocalDate birthday
) {
}
