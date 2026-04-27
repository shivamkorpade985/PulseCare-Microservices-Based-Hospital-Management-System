package com.hms.appointment.entity;

import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.utility.StringListConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ApRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private Long doctorId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "appointment_id",
            referencedColumnName = "id"
    )
    private Appointment appointment;

    private String symptoms; // symptoms reported by the patient
    private String diagnosis; // diagnosis made by the doctor
    private String tests; // tests ordered by the doctor (blood test, X-ray, etc.)
    private String notes; //it is a general notes about the appointment written by the doctor
    private String referral; // referral to another specialist or department by doctor
    private LocalDate followUpDate; // date for follow-up appointment
    private LocalDateTime createdAt; // timestamp when the record was created

    public ApRecordDTO toDTO(){
        return new ApRecordDTO(
                this.id,
                this.patientId,
                this.doctorId,
                this.appointment.getId(),
                StringListConverter.convertStringToList(this.symptoms),
                this.diagnosis,
                StringListConverter.convertStringToList(this.tests),
                this.notes,
                this.referral,
                null,
                this.followUpDate,
                this.createdAt
        );
    }

    public RecordDetails toRecordDetails(){
        return new RecordDetails(
                this.id,
                this.patientId,
                this.doctorId,
                null, // doctorName will be set in service layer
                this.appointment.getId(),
                StringListConverter.convertStringToList(this.symptoms),
                this.diagnosis,
                StringListConverter.convertStringToList(this.tests),
                this.notes,
                this.referral,
                this.followUpDate,
                this.createdAt
        );
    }
}
