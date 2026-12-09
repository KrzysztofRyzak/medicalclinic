package com.KrzysztofRyzak.medicalclinic.service;

import com.KrzysztofRyzak.medicalclinic.command.ChangePasswordCommand;
import com.KrzysztofRyzak.medicalclinic.dto.UserDto;
import com.KrzysztofRyzak.medicalclinic.exception.EmailAlreadyInUseException;
import com.KrzysztofRyzak.medicalclinic.exception.UserHasPatientException;
import com.KrzysztofRyzak.medicalclinic.exception.UserNotFoundException;
import com.KrzysztofRyzak.medicalclinic.mapper.UserMapper;
import com.KrzysztofRyzak.medicalclinic.model.User;
import com.KrzysztofRyzak.medicalclinic.repository.PatientRepository;
import com.KrzysztofRyzak.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PatientRepository patientRepository;

    public List<UserDto> getUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .toList();
    }

    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        return userMapper.toDto(user);
    }

    public UserDto addUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyInUseException(user.getEmail());
        }
        user.setId(null);
        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    public void deleteUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));

        if (patientRepository.existsByUser_Id(user.getId())) {
            throw new UserHasPatientException(email);
        }
        userRepository.delete(user);
    }

    public UserDto updateUser(String email, User updatedUser) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        user.setFirstName(updatedUser.getFirstName());
        user.setLastName(updatedUser.getLastName());
        user.setPhoneNumber(updatedUser.getPhoneNumber());

        User savedUser = userRepository.save(user);
        return userMapper.toDto(savedUser);
    }

    public void changePassword(String email, ChangePasswordCommand changePasswordCommand) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        user.setPassword(changePasswordCommand.newPassword());
        userRepository.save(user);
    }
}
