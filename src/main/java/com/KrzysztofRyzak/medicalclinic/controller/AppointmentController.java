package com.KrzysztofRyzak.medicalclinic.controller;

import com.KrzysztofRyzak.medicalclinic.command.BookAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.command.CreateAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.command.UpdateAppointmentCommand;
import com.KrzysztofRyzak.medicalclinic.dto.AppointmentDto;
import com.KrzysztofRyzak.medicalclinic.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDto createAppointment(@RequestBody CreateAppointmentCommand command) {
        return appointmentService.createAppointment(command);
    }

    @GetMapping
    public List<AppointmentDto> getAppointments() {
        return appointmentService.getAppointments();
    }

    @GetMapping("/{id}")
    public AppointmentDto getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    @GetMapping("/available/{doctorId}")
    public List<AppointmentDto> getAvailableAppointments(@PathVariable Long doctorId) {
        return appointmentService.getAvailableAppointments(doctorId);
    }

    @PatchMapping("/{appointmentId}/book")
    public AppointmentDto bookAppointment(@PathVariable Long appointmentId, @RequestBody BookAppointmentCommand command) {
        return appointmentService.bookAppointment(appointmentId, command);
    }

    @GetMapping("/patient/{patientId}")
    public List<AppointmentDto> getPatientAppointments(@PathVariable Long patientId) {
        return appointmentService.getPatientAppointments(patientId);
    }

    @PutMapping("/{appointmentId}")
    public AppointmentDto updateAppointment(@PathVariable Long appointmentId, @RequestBody UpdateAppointmentCommand command) {
        return appointmentService.updateAppointment(appointmentId, command);
    }

    @DeleteMapping("/{appointmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long appointmentId) {
        appointmentService.deleteAppointment(appointmentId);
    }
}
