package com.KrzysztofRyzak.medicalclinic.service;

import com.KrzysztofRyzak.medicalclinic.command.CreatePatientCommand;
import com.KrzysztofRyzak.medicalclinic.dto.PatientDto;
import com.KrzysztofRyzak.medicalclinic.exception.PatientAlreadyExistsException;
import com.KrzysztofRyzak.medicalclinic.exception.PatientNotFoundException;
import com.KrzysztofRyzak.medicalclinic.exception.UserNotFoundException;
import com.KrzysztofRyzak.medicalclinic.mapper.PatientMapper;
import com.KrzysztofRyzak.medicalclinic.model.Patient;
import com.KrzysztofRyzak.medicalclinic.model.User;
import com.KrzysztofRyzak.medicalclinic.repository.PatientRepository;
import com.KrzysztofRyzak.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;
    private final UserRepository userRepository;

    public List<PatientDto> getPatients() {
        return patientRepository.findAll().stream()
                .map(patientMapper::toDto)
                .toList();
    }

    public PatientDto getPatientByEmail(String email) {
        Patient patient = patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        return patientMapper.toDto(patient);
    }

    public PatientDto addPatient(CreatePatientCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId()));
        if (patientRepository.existsByUser_Id(user.getId())) {
            throw new PatientAlreadyExistsException(user.getId());
        }
        Patient patient = new Patient();
        patient.setIdCardNo(command.idCardNo());
        patient.setBirthday(command.birthday());
        patient.setUser(user);
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDto(savedPatient);
    }

    public void deletePatient(String email) {
        Patient patient = patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        patientRepository.delete(patient);
    }

    public PatientDto updatePatient(String email, Patient updatedPatient) {
        Patient patient = patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
        patient.setIdCardNo(updatedPatient.getIdCardNo());
        patient.setBirthday(updatedPatient.getBirthday());
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDto(savedPatient);
    }

}
