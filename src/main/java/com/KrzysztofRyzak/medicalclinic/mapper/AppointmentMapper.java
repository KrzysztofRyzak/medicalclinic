package com.KrzysztofRyzak.medicalclinic.mapper;

import com.KrzysztofRyzak.medicalclinic.dto.AppointmentDto;
import com.KrzysztofRyzak.medicalclinic.model.Appointment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    @Mapping(source = "doctor.id", target = "doctorId")
    @Mapping(source = "patient.id", target = "patientId")
    AppointmentDto toDto(Appointment appointment);
}
