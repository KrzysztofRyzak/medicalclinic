package com.KrzysztofRyzak.medicalclinic.mapper;

import com.KrzysztofRyzak.medicalclinic.dto.UserDto;
import com.KrzysztofRyzak.medicalclinic.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
}
