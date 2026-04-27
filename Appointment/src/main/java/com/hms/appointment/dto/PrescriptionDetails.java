package com.hms.appointment.dto;

import com.hms.appointment.entity.Medicine;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionDetails {

    private Long id;
    private Long patientId;
    private Long doctorId;
    private String doctorName;

    private Long appointmentId;
    private LocalDate prescriptionDate;
    private String notes; //notes related to prescription medicines
    private List<MedicineDTO> medicines;
}
