package com.hms.pharmacy.dto;

import com.hms.pharmacy.entity.Sale;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleDTO {

    private Long id;

    private Long prescriptionId;
    private LocalDateTime saleDate;
    private LocalDateTime updatedDate;
    private Double totalAmount;

    // 🔥 One Sale → Many Items
//        @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
//        private List<SaleItem> items;

    public Sale toEntity(){
        return new Sale(
                this.id,
                this.prescriptionId,
                this.saleDate,
                this.updatedDate,
                this.totalAmount
        );
    }

}
