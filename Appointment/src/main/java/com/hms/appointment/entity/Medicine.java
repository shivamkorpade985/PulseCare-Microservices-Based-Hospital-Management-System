package com.hms.appointment.entity;

import com.hms.appointment.dto.MedicineDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Long medicineId; // reference to a medicine catalog if exists
    private String dosage;
    private String frequency; //  "1-0-1" e.g., "Twice a day"
    private Integer duration; // duration in days
    private String route;// e.g., Oral, Intravenous
    private String type; // e.g., Tablet, Syrup, Injection
    private String instructions; // any special instructions for the medicine

    @ManyToOne(fetch = FetchType.LAZY) //it is better than OneToMany as one prescription can have multiple medicines
    @JoinColumn(
            name = "prescription_id",
            referencedColumnName = "id"
    )
    private Prescription prescription;

    public MedicineDTO toDto(){
        return new MedicineDTO(
                this.id,
                this.name,
                this.medicineId,
                this.dosage,
                this.frequency,
                this.duration,
                this.route,
                this.type,
                this.instructions,
                this.prescription.getId()
        );
    }

}
