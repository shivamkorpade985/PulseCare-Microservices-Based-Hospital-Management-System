package com.hms.pharmacy.entity;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.enums.StockStatus;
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
@Table(
        name = "medicine_inventory",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_medicine_batch",
                        columnNames = {"medicine_id", "batch_no"}
                )
        }
)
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

    @Column(name = "initial_quantity", nullable = false)
    private Integer initialQuantity; // To track the initial quantity added to inventory

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockStatus status;

    public MedicineInventoryDTO toDTO(){
        return new MedicineInventoryDTO(
                this.id,
                this.medicine != null ? this.medicine.getId() : null, // Only set the medicine ID in the DTO
                this.batchNo,
                this.quantity,
                this.expiryDate,
                this.addedDate,
                this.initialQuantity,
                this.status
        );
    }

}
