package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.exception.HmsException;

import java.util.List;

public interface MedicineInventoryService {

    MedicineInventoryDTO getMedicineById(Long id) throws HmsException;
    List<MedicineInventoryDTO> getAllMedicines() throws HmsException;
    MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicineInventoryDTO) throws HmsException;

    String sellStock(Long medicineId, int quantity) throws HmsException;

    MedicineInventoryDTO updateMedicine(MedicineInventoryDTO medicineInventoryDTO) throws HmsException;
    public void deleteExpiredMedicines() throws HmsException;
}
