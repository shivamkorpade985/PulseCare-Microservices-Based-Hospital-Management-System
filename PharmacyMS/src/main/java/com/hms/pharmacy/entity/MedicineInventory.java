package com.hms.pharmacy.entity;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class MedicineInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign Key (Medicine ID)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id",nullable = false)
    private Medicine medicine;

    @Column(name = "batch_no", nullable = false)
    private String batchNo;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "added_date", nullable = false)
    private LocalDate addedDate;

    public MedicineInventoryDTO toDTO(){
        return new MedicineInventoryDTO(
                this.id,
                medicine != null ? this.medicine.getId() : null, // Only set the medicine ID in the DTO
                this.batchNo,
                this.quantity,
                this.expiryDate,
                this.addedDate
        );
    }

}
