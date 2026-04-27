package com.hms.appointment.entity;

import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime appointmentTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.SCHEDULED; // default status is SCHEDULED

    private String reason; // reason for appointment by patient
    private String notes; // notes added by doctor after appointment

    public AppointmentDTO toDTO(){
        return new AppointmentDTO(this.id, this.patientId, this.doctorId, this.appointmentTime, this.status, this.reason, this.notes);
    }

    public Appointment(Long id){
        this.id = id;
    }

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = Status.SCHEDULED;
        }
    }

}
