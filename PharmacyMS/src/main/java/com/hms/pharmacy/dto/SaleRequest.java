package com.hms.pharmacy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SaleRequest {

    private Long prescriptionId;
    private Double totalAmount;
    private List<SaleItemDTO> saleItems;

}
