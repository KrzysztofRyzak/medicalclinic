package com.KrzysztofRyzak.medicalclinic.controller;

import com.KrzysztofRyzak.medicalclinic.ChangePasswordCommand;
import com.KrzysztofRyzak.medicalclinic.dto.PatientDto;
import com.KrzysztofRyzak.medicalclinic.exception.EmailAlreadyInUseException;
import com.KrzysztofRyzak.medicalclinic.exception.PatientNotFoundException;
import com.KrzysztofRyzak.medicalclinic.model.Patient;
import com.KrzysztofRyzak.medicalclinic.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PatientControllerTest {
    @MockitoBean
    PatientService patientService;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void getPatients_DataCorrect_PatientsReturned() throws Exception {
        // given
        List<PatientDto> patients = List.of(new PatientDto("jan.kowalski@example.com",
                        "Jan", "Kowalski", "123456789",
                        LocalDate.of(1995, 5, 15)),
                new PatientDto("anna.nowak@example.com",
                        "Anna", "Nowak", "987654321",
                        LocalDate.of(1998, 8, 22)));
        when(patientService.getPatients()).thenReturn(patients);

        // when & then
        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").value("jan.kowalski@example.com"))
                .andExpect(jsonPath("$[0].firstName").value("Jan"))
                .andExpect(jsonPath("$[0].lastName").value("Kowalski"))
                .andExpect(jsonPath("$[0].phoneNumber").value("123456789"))
                .andExpect(jsonPath("$[0].birthday").value("1995-05-15"))
                .andExpect(jsonPath("$[1].email").value("anna.nowak@example.com"))
                .andExpect(jsonPath("$[1].firstName").value("Anna"))
                .andExpect(jsonPath("$[1].lastName").value("Nowak"))
                .andExpect(jsonPath("$[1].phoneNumber").value("987654321"))
                .andExpect(jsonPath("$[1].birthday").value("1998-08-22"));
    }

    @Test
    void getPatientByEmail_PatientExists_PatientReturned() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        PatientDto patient = new PatientDto(email, "Jan", "Kowalski", "123456789",
                LocalDate.of(1995, 5, 15));
        when(patientService.getPatientByEmail(email)).thenReturn(patient);

        // when & then
        mockMvc.perform(get("/patients/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.phoneNumber").value("123456789"))
                .andExpect(jsonPath("$.birthday").value("1995-05-15"));
    }

    @Test
    void addPatient_PatientDoesNotExist_PatientReturned() throws Exception {
        // given
        Patient patient = new Patient("jan.kowalski@example.com", "Password123!",
                "ABC123456", "Jan", "Kowalski", "123456789",
                LocalDate.of(1995, 5, 15));
        PatientDto patientDto = new PatientDto("jan.kowalski@example.com",
                "Jan", "Kowalski", "123456789",
                LocalDate.of(1995, 5, 15));
        when(patientService.addPatient(any(Patient.class))).thenReturn(patientDto);

        // when & then
        mockMvc.perform(post("/patients")
                        .content(objectMapper.writeValueAsString(patient))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("jan.kowalski@example.com"))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.phoneNumber").value("123456789"))
                .andExpect(jsonPath("$.birthday").value("1995-05-15"));
    }

    @Test
    void deletePatient_PatientExists_PatientDeleted() throws Exception {
        // given
        String email = "jan.kowalski@example.com";

        // when & then
        mockMvc.perform(delete("/patients/{email}", email))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(patientService).deletePatient(email);
    }

    @Test
    void updatePatient_PatientExists_UpdatedPatientReturned() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        Patient updatedPatient = new Patient(null, null,
                "XYZ654321", "Adam", "Nowak", "987654321",
                LocalDate.of(1998, 8, 22));
        PatientDto patientDto = new PatientDto(email,
                "Adam", "Nowak", "987654321",
                LocalDate.of(1998, 8, 22));
        when(patientService.updatePatient(eq(email), any(Patient.class)))
                .thenReturn(patientDto);

        // when & then
        mockMvc.perform(put("/patients/{email}", email)
                        .content(objectMapper.writeValueAsString(updatedPatient))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Adam"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.phoneNumber").value("987654321"))
                .andExpect(jsonPath("$.birthday").value("1998-08-22"));
    }

    @Test
    void changePassword_PatientExists_PasswordChanged() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        ChangePasswordCommand changePasswordCommand = new ChangePasswordCommand("NewPassword456!");

        // when & then
        mockMvc.perform(patch("/patients/{email}/password", email)
                        .content(objectMapper.writeValueAsString(changePasswordCommand))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(patientService).changePassword(email, changePasswordCommand);
    }

    @Test
    void getPatientByEmail_PatientDoesNotExist_PatientNotFoundExceptionThrown() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        when(patientService.getPatientByEmail(email)).thenThrow(new PatientNotFoundException(email));

        // when & then
        mockMvc.perform(get("/patients/{email}", email))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Patient not found with email: " + email));
    }

    @Test
    void addPatient_PatientAlreadyExists_EmailAlreadyInUseExceptionThrown() throws Exception {
        // given
        Patient patient = new Patient("jan.kowalski@example.com",
                "Password123!", "ABC123456", "Jan", "Kowalski",
                "123456789", LocalDate.of(1995, 5, 15));
        when(patientService.addPatient(any(Patient.class)))
                .thenThrow(new EmailAlreadyInUseException(patient.getEmail()));

        // when & then
        mockMvc.perform(post("/patients")
                        .content(objectMapper.writeValueAsString(patient))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Email already in use: " + patient.getEmail()));
    }

    @Test
    void deletePatient_PatientDoesNotExist_PatientNotFoundExceptionThrown() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        doThrow(new PatientNotFoundException(email)).when(patientService).deletePatient(email);

        // when & then
        mockMvc.perform(delete("/patients/{email}", email))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Patient not found with email: " + email));
    }

    @Test
    void updatePatient_PatientDoesNotExist_PatientNotFoundExceptionThrown() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        Patient updatedPatient = new Patient(null, null,
                "XYZ654321", "Adam", "Nowak", "987654321",
                LocalDate.of(1998, 8, 22));
        when(patientService.updatePatient(eq(email), any(Patient.class)))
                .thenThrow(new PatientNotFoundException(email));

        // when & then
        mockMvc.perform(put("/patients/{email}", email)
                        .content(objectMapper.writeValueAsString(updatedPatient))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Patient not found with email: " + email));
    }

    @Test
    void changePassword_PatientDoesNotExist_PatientNotFoundExceptionThrown() throws Exception {
        // given
        String email = "jan.kowalski@example.com";
        ChangePasswordCommand changePasswordCommand =
                new ChangePasswordCommand("NewPassword456!");
        doThrow(new PatientNotFoundException(email)).when(patientService).changePassword(email, changePasswordCommand);

        // when & then
        mockMvc.perform(patch("/patients/{email}/password", email)
                        .content(objectMapper.writeValueAsString(changePasswordCommand))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Patient not found with email: " + email));
    }
}
