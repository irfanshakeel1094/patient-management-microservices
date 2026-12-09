package com.pm.patientservice.service;

import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotExistsException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {

    private PatientRepository patientrepo;
    private final KafkaProducer kafkaProducer;

    private final BillingServiceGrpcClient billingServiceGrpcClient;
    public PatientService(PatientRepository patientrepo, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer){
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
        this.patientrepo = patientrepo;
    }


    public List<PatientResponseDTO> getPatients(){
        List<Patient> patients = patientrepo.findAll();
        return patients.stream().map(PatientMapper::toDTO).toList();
    }
    public PatientResponseDTO createPatient(PatientRequestDTO request){
        if(patientrepo.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException("A patient with this email already exists" + request.getEmail());
        }
        Patient patient = PatientMapper.toRequestDTO(request);
        Patient savedPatient = patientrepo.save(patient);
        billingServiceGrpcClient.createBillingAccount(savedPatient.getId().toString(), savedPatient.getName(), savedPatient.getEmail());
        kafkaProducer.sendEvent(savedPatient);
        return PatientMapper.toDTO(savedPatient);
    }
    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO request){
        if(!patientrepo.existsByEmailAndIdNot(request.getEmail(),id)){
            throw new EmailAlreadyExistsException("A patient with UUID "+ id+" does not exist");
        }
        Patient patient = patientrepo.findById(id).orElseThrow(()->new PatientNotExistsException("A patient with UUID "+ id+" does not exist"));
        patient.setName(request.getName());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setRegisteredDate(request.getRegisteredDate());
        Patient updatedPatient = patientrepo.save(patient);

        return PatientMapper.toDTO(updatedPatient);
    }
    public void deletePatient(UUID id){
        if(!patientrepo.existsById(id)){
            throw new PatientNotExistsException("A patient with UUID "+ id+" does not exist");
        }
        patientrepo.deleteById(id);
    }
}
