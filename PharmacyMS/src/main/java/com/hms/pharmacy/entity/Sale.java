package com.hms.pharmacy.entity;

import com.hms.pharmacy.dto.SaleDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Sale {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "prescription_id")
        private Long prescriptionId;

        @Column(name = "sale_date", nullable = false)
        private LocalDateTime saleDate;


        private LocalDateTime updatedDate;

        @Column(name = "total_amount")
        private Double totalAmount;

        //  One Sale → Many Items
//        @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
//        private List<SaleItem> items;

        public SaleDTO toDTO(){
                return new SaleDTO(
                        this.id,
                        this.prescriptionId,
                        this.saleDate,
                        this.updatedDate,
                        this.totalAmount
                );
        }

        // 🔥 Default Values
        @PrePersist
        public void setDefaults() {
                if (this.saleDate == null) {
                        this.saleDate = LocalDateTime.now();
                }
                if (this.totalAmount == null) {
                        this.totalAmount = 0.0;
                }
        }

        public Sale(Long id){
                this.id = id;
        }
}