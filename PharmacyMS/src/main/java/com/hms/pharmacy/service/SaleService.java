package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.entity.SaleItem;
import com.hms.pharmacy.exception.HmsException;

import java.util.List;

public interface SaleService {

    Long createSale(SaleRequest request) throws HmsException;
    void updateSale(SaleDTO dto) throws HmsException;

    SaleDTO getSaleById(Long id) throws HmsException;

    SaleDTO getSaleByPrescriptionId(Long prescriptionId) throws HmsException;

    void deleteSale(Long id) throws HmsException;
}
