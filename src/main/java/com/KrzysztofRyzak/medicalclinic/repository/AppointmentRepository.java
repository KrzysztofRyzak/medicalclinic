package com.KrzysztofRyzak.medicalclinic.repository;

import com.KrzysztofRyzak.medicalclinic.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctor_IdAndPatientIsNullAndStartTimeAfter(Long doctorId, LocalDateTime now);

    List<Appointment> findByPatient_Id(Long patientId);
    boolean existsByDoctor_IdAndStartTimeBeforeAndEndTimeAfter(Long doctorId, LocalDateTime endTime,
                                                               LocalDateTime startTime);

    boolean existsByDoctor_IdAndIdNotAndStartTimeBeforeAndEndTimeAfter(Long doctorId, Long appointmentId,
            LocalDateTime endTime, LocalDateTime startTime);
}
