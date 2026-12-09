package com.pm.patientservice.mapper;

import com.pm.patientservice.model.Patient;
import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;

public class PatientMapper {
    public static PatientResponseDTO toDTO(Patient patient){
        PatientResponseDTO patientDTO = new PatientResponseDTO();
        patientDTO.setId(patient.getId().toString());
        patientDTO.setName(patient.getName().toString());
        patientDTO.setEmail(patient.getEmail().toString());
        patientDTO.setAddress(patient.getAddress().toString());
        patientDTO.setDateOfBirth(patient.getDateOfBirth().toString());
        return patientDTO;
    }
    public static Patient toRequestDTO(PatientRequestDTO patientreq){
        Patient patient = new Patient();
        patient.setName(patientreq.getName());
        patient.setEmail(patientreq.getEmail());
        patient.setAddress(patientreq.getAddress());
        patient.setDateOfBirth(patientreq.getDateOfBirth());
        patient.setRegisteredDate(patientreq.getRegisteredDate());
        return patient;
    }
}
