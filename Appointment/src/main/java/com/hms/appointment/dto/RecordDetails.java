package com.hms.appointment.dto;

import com.hms.appointment.entity.Appointment;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RecordDetails {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private String doctorName;
    private Long appointmentId; // reference to the appointment for which this record is created

    private List<String> symptoms; // symptoms reported by the patient
    private String diagnosis; // diagnosis made by the doctor
    private List<String> tests; // tests ordered by the doctor (blood test, X-ray, etc.)
    private String notes; //it is a general notes about the appointment written by the doctor
    private String referral; // referral to another specialist or department by doctor
    private LocalDate followUpDate; // date for follow-up appointment
    private LocalDateTime createdAt;
}
