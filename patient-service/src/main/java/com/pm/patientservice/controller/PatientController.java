package com.pm.patientservice.controller;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.dto.validator.CreatePatientValidationGroup;
import com.pm.patientservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@Tag(name = "Patient", description = "API for managing Patients")
public class PatientController {
    private final PatientService patientservice;

    public PatientController(PatientService patientservice) {
        this.patientservice = patientservice;
    }

    @GetMapping()
    @Operation(summary = "Get Patients")
    public ResponseEntity<List<PatientResponseDTO>> getPatients(){
        List<PatientResponseDTO> patients = patientservice.getPatients();
        return ResponseEntity.ok().body(patients);
    }
    @PostMapping()
    @Operation(summary  = "Create a new Patient")
    public ResponseEntity<PatientResponseDTO> savePatient(@Validated({Default.class, CreatePatientValidationGroup.class}) @RequestBody PatientRequestDTO request){
        PatientResponseDTO patient = patientservice.createPatient(request);
        return ResponseEntity.ok().body(patient);
    }
    @PutMapping("/{id}")
    @Operation(summary  = "Update a new Patient")
    public ResponseEntity<PatientResponseDTO> updatePatient(@Validated({Default.class}) @RequestBody PatientRequestDTO request, @PathVariable UUID id){
        PatientResponseDTO patient = patientservice.updatePatient(id,request);
        return ResponseEntity.ok().body(patient);
    }
    @DeleteMapping("/{id}")
    @Operation(summary  = "Delete a new Patient")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id){
        patientservice.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

}
