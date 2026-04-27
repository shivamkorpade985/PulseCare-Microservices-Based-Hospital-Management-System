package com.hms.appointment.entity;


import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Prescription {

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


    private LocalDate prescriptionDate;
    private String notes; //notes related to prescription medicines

    public Prescription(Long id){
        this.id = id;
    }

    public PrescriptionDTO toDTO(){
        return new PrescriptionDTO(
                this.id,
                this.patientId,
                this.doctorId,
                this.appointment.getId(),
                this.prescriptionDate,
                this.notes,
                null // Medicines will be set separately
        );
    }

    public PrescriptionDetails toDetails(){
        return new PrescriptionDetails(
                this.id,
                this.patientId,
                this.doctorId,
                null,
                this.appointment.getId(),
                this.prescriptionDate,
                this.notes,
                null
        );
    }


}