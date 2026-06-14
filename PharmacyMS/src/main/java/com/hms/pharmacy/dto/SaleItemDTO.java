package com.hms.pharmacy.dto;

import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.entity.Sale;
import com.hms.pharmacy.entity.SaleItem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleItemDTO {

    private Long id;
    private Long saleId;
    private Long medicineId;
    private String batchNo;

    private Integer quantity;
    private Double unitPrice;

    public SaleItem toEntity(){
        return new SaleItem(
                this.id,
                new Sale(this.saleId), // Only set the ID for association
                new Medicine(this.medicineId), // Only set the ID for association
                this.batchNo,
                this.quantity,
                this.unitPrice
        );
    }

}
