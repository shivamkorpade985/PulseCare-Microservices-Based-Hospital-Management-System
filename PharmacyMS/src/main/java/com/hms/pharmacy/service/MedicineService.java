package com.hms.pharmacy.service;


import com.hms.pharmacy.dto.MedicineDTO;
import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.exception.HmsException;

import java.util.List;

public interface MedicineService {

    public Long addMedicine(MedicineDTO medicineDTO) throws HmsException;
    public MedicineDTO getMedicineById(Long id) throws HmsException;
    public void updateMedicine(MedicineDTO medicineDTO) throws HmsException;
//    public void deleteMedicine(Long id) throws HmsException;

    public List<MedicineDTO> getAllMedicines();
    Integer getStockById(Long id) throws HmsException;
    Integer addStock(Long id,Integer quantity) throws HmsException;
    Integer removeStock(Long id,Integer quantity) throws HmsException;
}
