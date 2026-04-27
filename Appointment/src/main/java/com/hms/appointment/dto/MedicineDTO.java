package com.hms.appointment.dto;


import com.hms.appointment.entity.Medicine;
import com.hms.appointment.entity.Prescription;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicineDTO {

    private Long id;
    private String name;
    private Long medicineId;
    private String dosage;
    private String frequency; //  "1-0-1" e.g., "Twice a day"
    private Integer duration; // duration in days
    private String route;// e.g., Oral, Intravenous
    private String type; // e.g., Tablet, Syrup, Injection
    private String instructions; // any special instructions for the medicine

    private Long prescriptionId;

    public Medicine toEntity(){
        return new Medicine( this.id, this.name, this.medicineId, this.dosage, this.frequency, this.duration, this.route, this.type, this.instructions, new Prescription(prescriptionId));

    }
}
