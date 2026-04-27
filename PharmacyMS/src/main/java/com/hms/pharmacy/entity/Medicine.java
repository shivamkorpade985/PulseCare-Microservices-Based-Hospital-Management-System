package com.hms.pharmacy.entity;

import com.hms.pharmacy.dto.MedicineDTO;
import com.hms.pharmacy.enums.MedicineCategory;
import com.hms.pharmacy.enums.MedicineType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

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
    private String dosage;

    @Enumerated(EnumType.STRING)
    private MedicineCategory category;
    @Enumerated(EnumType.STRING)
    private MedicineType type;
    private String manufacturer;
    private Integer unitPrice;
    private Integer stock; //current Stock Quantity
    private LocalDateTime createdAt;

    public Medicine(Long id) {
        this.id = id;
    }

    public MedicineDTO toDTO(){
      return new MedicineDTO(
              this.id,
              this.name,
              this.dosage,
              this.category,
              this.type,
              this.manufacturer,
              this.unitPrice,
              this.stock,
              this.createdAt
      );
    }
}