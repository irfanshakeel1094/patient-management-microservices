package com.pm.analyticsservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaConsumer {
    public static final Logger log = LoggerFactory.getLogger(KafkaConsumer.class);
    @KafkaListener(topics = "patient-events", groupId = "analytics-service")
    public void consumeEvent(String event){

        try {
            PatientEvent patientEvent = PatientEvent.parseFrom(event.getBytes());
            log.info("Received PatientEvent from Kafka: {}", patientEvent);
            log.info("Patient ID: {}", patientEvent.getPatientId());
            log.info("Patient Name: {}", patientEvent.getName());
            log.info("Patient Email: {}", patientEvent.getEmail());
            log.info("Event Type: {}", patientEvent.getEventType());
        }catch(InvalidProtocolBufferException e){
            log.error("Error parsing PatientEvent from Kafka: {}",e.getMessage());
        }
    }
}
