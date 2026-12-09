package com.KrzysztofRyzak.medicalclinic.repository;

import com.KrzysztofRyzak.medicalclinic.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUser_Email(String email);
    boolean existsByUser_Id(Long userId);
}
