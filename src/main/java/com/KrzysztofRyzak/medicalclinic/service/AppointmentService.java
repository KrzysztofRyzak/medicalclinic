package com.KrzysztofRyzak.medicalclinic.service;

import com.KrzysztofRyzak.medicalclinic.command.BookAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.command.CreateAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.command.UpdateAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.dto.AppointmentDto;
import com.KrzysztofRyzak.medicalclinic.exception.*;
import com.KrzysztofRyzak.medicalclinic.mapper.AppointmentMapper;
import com.KrzysztofRyzak.medicalclinic.model.Appointment;
import com.KrzysztofRyzak.medicalclinic.model.Doctor;
import com.KrzysztofRyzak.medicalclinic.model.Patient;
import com.KrzysztofRyzak.medicalclinic.repository.AppointmentRepository;
import com.KrzysztofRyzak.medicalclinic.repository.DoctorRepository;
import com.KrzysztofRyzak.medicalclinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentMapper appointmentMapper;

    private void validateAppointmentTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new InvalidAppointmentTimeException("Appointment start time and end time are required");
        }
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Appointment must start in the future");
        }
        if (!endTime.isAfter(startTime)) {
            throw new InvalidAppointmentTimeException("Appointment end time must be after start time");
        }
        if (!isFullQuarter(startTime) || !isFullQuarter(endTime)) {
            throw new InvalidAppointmentTimeException("Appointment time must be a full quarter of an hour");
        }
    }

    private boolean isFullQuarter(LocalDateTime time) {
        return time.getMinute() % 15 == 0
                && time.getSecond() == 0
                && time.getNano() == 0;
    }

    public AppointmentDto createAppointment(CreateAppointmentCommand command) {
        Doctor doctor = doctorRepository.findById(command.doctorId())
                .orElseThrow(() -> new DoctorNotFoundException(command.doctorId()));
        validateAppointmentTime(command.startTime(), command.endTime());
        if (appointmentRepository.existsByDoctor_IdAndStartTimeBeforeAndEndTimeAfter(doctor.getId(), command.endTime(),
                command.startTime())) {
            throw new AppointmentTimeConflictException(doctor.getId());
        }
        Appointment appointment = new Appointment();
        appointment.setStartTime(command.startTime());
        appointment.setEndTime(command.endTime());
        appointment.setDoctor(doctor);
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return appointmentMapper.toDto(savedAppointment);
    }

    public List<AppointmentDto> getAppointments() {
        return appointmentRepository.findAll().stream()
                .map(appointmentMapper::toDto)
                .toList();
    }

    public AppointmentDto getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
        return appointmentMapper.toDto(appointment);
    }

    public List<AppointmentDto> getAvailableAppointments(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new DoctorNotFoundException(doctorId);
        }
        return appointmentRepository.findByDoctor_IdAndPatientIsNullAndStartTimeAfter(doctorId, LocalDateTime.now())
                .stream()
                .map(appointmentMapper::toDto)
                .toList();
    }

    public AppointmentDto bookAppointment(Long appointmentId, BookAppointmentCommand command) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        if (appointment.getPatient() != null) {
            throw new AppointmentAlreadyBookedException(appointmentId);
        }
        if (!appointment.getStartTime().isAfter(LocalDateTime.now())) {
            throw new InvalidAppointmentTimeException("Cannot book an appointment in the past");
        }
        Patient patient = patientRepository.findById(command.patientId())
                .orElseThrow(() -> new PatientNotFoundException(command.patientId()));
        appointment.setPatient(patient);
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return appointmentMapper.toDto(savedAppointment);
    }

    public List<AppointmentDto> getPatientAppointments(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(patientId);
        }
        return appointmentRepository.findByPatient_Id(patientId).stream()
                .map(appointmentMapper::toDto)
                .toList();
    }

    public AppointmentDto updateAppointment(Long appointmentId, UpdateAppointmentCommand command) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        validateAppointmentTime(command.startTime(), command.endTime());
        if (appointmentRepository.existsByDoctor_IdAndIdNotAndStartTimeBeforeAndEndTimeAfter(
                appointment.getDoctor().getId(), appointmentId, command.endTime(), command.startTime())) {
            throw new AppointmentTimeConflictException(appointment.getDoctor().getId());
        }
        appointment.setStartTime(command.startTime());
        appointment.setEndTime(command.endTime());
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return appointmentMapper.toDto(savedAppointment);
    }

    public void deleteAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(appointmentId));
        appointmentRepository.delete(appointment);
    }
}
