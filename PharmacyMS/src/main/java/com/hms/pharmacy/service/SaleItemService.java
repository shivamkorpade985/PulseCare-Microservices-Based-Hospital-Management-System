package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.exception.HmsException;

import java.util.List;

public interface SaleItemService {

    Long createSaleItem(SaleItemDTO dto) throws HmsException;
    void createMultipleSaleItems(Long saleId,Long medicineId, List<SaleItemDTO> dtos) throws HmsException;
    void updateSaleItem(SaleItemDTO dto) throws HmsException;

    List<SaleItemDTO> getSaleItemsBySaleId(Long saleId) throws HmsException;

    SaleItemDTO getSaleItemById(Long id) throws HmsException;

    void createSaleItems(Long saleId, List<SaleItemDTO> saleItemDTOS) throws HmsException;

}
