package com.hms.pharmacy.service.impl;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.MedicineInventoryRepository;
import com.hms.pharmacy.service.MedicineInventoryService;
import com.hms.pharmacy.service.MedicineService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineInventoryServiceImpl implements MedicineInventoryService {
    private final MedicineInventoryRepository medicineInventoryRepository;
    private final MedicineService medicineService;

    @Override
    public MedicineInventoryDTO getMedicineById(Long id) throws HmsException {
        return medicineInventoryRepository.findById(id)
                .orElseThrow(() -> new HmsException("MEDICINE_INVENTORY_NOT_FOUND")).toDTO();
    }

    @Override
    public List<MedicineInventoryDTO> getAllMedicines() throws HmsException {
        return medicineInventoryRepository.findAll()
                .stream()
                .map(MedicineInventory::toDTO)
                .toList();
    }

    @Override
    public MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicineInventoryDTO) throws HmsException {
        medicineInventoryDTO.setAddedDate(LocalDate.now());
        medicineService.addStock(medicineInventoryDTO.getMedicineId(),medicineInventoryDTO.getQuantity());
        return medicineInventoryRepository.save(medicineInventoryDTO.toEntity()).toDTO();
    }

    @Override
    public MedicineInventoryDTO updateMedicine(MedicineInventoryDTO medicineInventoryDTO) throws HmsException {
        MedicineInventoryDTO existingInventory = medicineInventoryRepository.findById(medicineInventoryDTO.getId())
                .orElseThrow(() -> new HmsException("MEDICINE_INVENTORY_NOT_FOUND")).toDTO();

        //int oldQty = existingInventory.getQuantity();
        //int newQty = medicineInventoryDTO.getQuantity();

        if(existingInventory.getQuantity() < medicineInventoryDTO.getQuantity()){
            medicineService.addStock(medicineInventoryDTO.getMedicineId(),medicineInventoryDTO.getQuantity() - existingInventory.getQuantity());
        }else if(existingInventory.getQuantity() > medicineInventoryDTO.getQuantity()) {
            medicineService.removeStock(medicineInventoryDTO.getMedicineId(),existingInventory.getQuantity() - medicineInventoryDTO.getQuantity());
        }
        existingInventory.setQuantity(medicineInventoryDTO.getQuantity());
        existingInventory.setBatchNo(medicineInventoryDTO.getBatchNo());
        existingInventory.setExpiryDate(medicineInventoryDTO.getExpiryDate());

        return medicineInventoryRepository
                .save(existingInventory.toEntity())
                .toDTO();
    }

    @Override
    public void deleteMedicine(Long id) throws HmsException {
        MedicineInventory medicineInventory = medicineInventoryRepository.findById(id)
                .orElseThrow(() -> new HmsException("MEDICINE_INVENTORY_NOT_FOUND"));

        medicineInventoryRepository.delete(medicineInventory);
    }

    //problem : deletion of expired medicines from inventory and also from medicine table is not handled here, we can handle that by creating a scheduler which will run at regular intervals and check for expired medicines and delete them from inventory and also update the stock in medicine table accordingly.
    // solution : we can create a scheduler which will run at regular intervals and check for expired medicines and delete them from inventory and also update the stock in medicine table accordingly.
}
