package com.hms.pharmacy.service.impl;

import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.entity.Sale;
import com.hms.pharmacy.entity.SaleItem;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.SaleItemRepository;
import com.hms.pharmacy.repository.SaleRepository;
import com.hms.pharmacy.service.MedicineInventoryService;
import com.hms.pharmacy.service.SaleItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SaleItemServiceImpl implements SaleItemService {
    private final SaleItemRepository saleItemRepository;
    private final SaleRepository saleRepository;
    private final MedicineInventoryService medicineInventoryService;

    @Override
    public Long createSaleItem(SaleItemDTO dto) throws HmsException {
        return saleItemRepository.save(dto.toEntity()).getId();
    }

    @Override
    public void createMultipleSaleItems(Long saleId, Long medicineId, List<SaleItemDTO> dtos) throws HmsException {

        dtos.stream().map(
                (x) -> {
                    x.setSaleId(saleId);
                    x.setMedicineId(medicineId);

                    return x.toEntity();
                }).forEach(saleItemRepository::save);

    }

    @Override
    public void updateSaleItem(SaleItemDTO dto) throws HmsException {

        SaleItem existingSaleItem = saleItemRepository.findById(dto.getId())
                .orElseThrow(() -> new HmsException("SALE_ITEM_NOT_FOUND"));

        existingSaleItem.setQuantity(dto.getQuantity());
        existingSaleItem.setUnitPrice(dto.getUnitPrice());
        saleItemRepository.save(existingSaleItem);
    }

    @Override
    public List<SaleItemDTO> getSaleItemsBySaleId(Long saleId) throws HmsException {
        Sale sale = saleRepository.findById(saleId).orElseThrow(() -> new HmsException("SALE_NOT_FOUND"));
        return saleItemRepository.findBySaleId(saleId)
                .stream()
                .map(SaleItem::toDTO)
                .toList();
    }

    @Override
    public SaleItemDTO getSaleItemById(Long id) throws HmsException {
        return saleItemRepository.findById(id)
                .orElseThrow(() -> new HmsException("SALE_ITEM_NOT_FOUND")).toDTO();
    }

    @Override
    public void createSaleItems(Long saleId, List<SaleItemDTO> saleItemDTOS) throws HmsException {


        for(SaleItemDTO saleItemDTO: saleItemDTOS){
            saleItemDTO.setSaleId(saleId);
            saleItemRepository.save(saleItemDTO.toEntity());
        }

    }
}
