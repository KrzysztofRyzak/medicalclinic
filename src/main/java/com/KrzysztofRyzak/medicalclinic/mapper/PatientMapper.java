package com.KrzysztofRyzak.medicalclinic.mapper;

import com.KrzysztofRyzak.medicalclinic.dto.PatientDto;
import com.KrzysztofRyzak.medicalclinic.model.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PatientMapper {
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "email")
    @Mapping(source = "user.firstName", target = "firstName")
    @Mapping(source = "user.lastName", target = "lastName")
    @Mapping(source = "user.phoneNumber", target = "phoneNumber")
    PatientDto toDto(Patient patient);
}
