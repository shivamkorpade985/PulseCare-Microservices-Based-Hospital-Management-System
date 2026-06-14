package com.hms.pharmacy.dto;

import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.entity.MedicineInventory;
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
public class MedicineInventoryDTO {


    private Long id;

    // Foreign Key (Medicine ID)
    private Long medicineId; // Linked to medicine entity
    private String batchNo; //Batch Number of the medicine
    private Integer quantity; // Quantity of the medicine
    private LocalDate expiryDate; // Expiry data of the batch
    private LocalDate addedDate;
    private Integer initialQuantity; // To track the initial quantity added to inventory
    private StockStatus status;

    public MedicineInventory toEntity(){

        return new MedicineInventory(
                this.id,
                new Medicine(this.medicineId), // Only set the ID for the medicine reference
                this.batchNo,
                this.quantity,
                this.expiryDate,
                this.addedDate,
                this.initialQuantity,
                this.status
        );
    }
}
