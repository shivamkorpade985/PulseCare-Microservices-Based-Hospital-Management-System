package com.hms.pharmacy.service.impl;

import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.entity.Sale;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.SaleItemRepository;
import com.hms.pharmacy.repository.SaleRepository;
import com.hms.pharmacy.service.MedicineInventoryService;
import com.hms.pharmacy.service.SaleItemService;
import com.hms.pharmacy.service.SaleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final MedicineInventoryService medicineInventoryService;
    private final SaleItemService saleItemService;

    @Override
    @Transactional
    public Long createSale(SaleRequest dto) throws HmsException {
        if(saleRepository.existsSaleByPrescriptionId(dto.getPrescriptionId())){
            throw new HmsException("SALE_ALREADY_EXISTS");
        }

        for(SaleItemDTO saleItem: dto.getSaleItems()){
            saleItem.setBatchNo(medicineInventoryService.sellStock(saleItem.getMedicineId(), saleItem.getQuantity())); //Sell stock method gives batch details in return which is set in sale item for record
        }
        Sale sale = new Sale(null, dto.getPrescriptionId(), LocalDateTime.now(), null, dto.getTotalAmount());

        sale = saleRepository.save(sale);
        saleItemService.createSaleItems(sale.getId(), dto.getSaleItems());;
        return sale.getId();
    }


    @Override
    public void updateSale(SaleDTO dto) throws HmsException {
        Sale sale = saleRepository.findById(dto.getId())
                .orElseThrow(() -> new HmsException("SALE_NOT_FOUND"));

        sale.setUpdatedDate(LocalDateTime.now());
        sale.setTotalAmount(dto.getTotalAmount());
        saleRepository.save(sale);
    }

    @Override
    public SaleDTO getSaleById(Long id) throws HmsException {
        return saleRepository.findById(id)
                .orElseThrow(() -> new HmsException("SALE_NOT_FOUND")).toDTO();
    }

    @Override
    public SaleDTO getSaleByPrescriptionId(Long prescriptionId) throws HmsException {
        return saleRepository.findByPrescriptionId(prescriptionId)
                .orElseThrow(() -> new HmsException("SALE_NOT_FOUND")).toDTO();
    }

    @Override
    public void deleteSale(Long id) throws HmsException {
        saleRepository.deleteById(id);
    }
}
