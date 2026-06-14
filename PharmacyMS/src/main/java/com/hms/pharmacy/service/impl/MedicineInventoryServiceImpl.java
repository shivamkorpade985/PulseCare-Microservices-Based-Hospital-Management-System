package com.hms.pharmacy.service.impl;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.enums.StockStatus;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.MedicineInventoryRepository;
import com.hms.pharmacy.service.MedicineInventoryService;
import com.hms.pharmacy.service.MedicineService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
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
    public MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicine) throws HmsException {
        medicine.setAddedDate(LocalDate.now());
        medicineService.addStock(medicine.getMedicineId(),medicine.getQuantity());
        medicine.setInitialQuantity(medicine.getQuantity());
        medicine.setStatus(StockStatus.ACTIVE);
        return medicineInventoryRepository.save(medicine.toEntity()).toDTO();
    }

    @Override
    @Transactional
    public String sellStock(Long medicineId, int quantity) throws HmsException {
        List<MedicineInventory> inventories = medicineInventoryRepository.findByMedicineIdAndExpiryDateGreaterThanEqualAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(medicineId, LocalDate.now(), 0,StockStatus.ACTIVE);
        if(inventories.isEmpty()){
            throw new HmsException("OUT_OF_STOCK");
        }


        StringBuilder batchDetails = new StringBuilder();
        int remainingQuantity = quantity;
        for(MedicineInventory inventory:inventories){
            if(remainingQuantity <= 0){
                break;
            }
            int availableQuantity = inventory.getQuantity();
            if (availableQuantity <= remainingQuantity){
                // use up the entire batch
                batchDetails.append(String.format("Batch %s: %d units \n",inventory.getBatchNo(), availableQuantity));
                remainingQuantity -= availableQuantity;
                inventory.setQuantity(0);
                inventory.setStatus(StockStatus.EXPIRED);

            }else{
                // use part of the batch
                batchDetails.append(String.format("Batch %s: %d units \n",inventory.getBatchNo(), remainingQuantity));
                inventory.setQuantity(availableQuantity - remainingQuantity);
                remainingQuantity = 0;
            }
               // medicineInventoryRepository.save(inventory); // saving the updated inventory after selling the stock
        }

        if(remainingQuantity > 0){
            throw new HmsException("INSUFFICIENT_STOCK");
        }

        medicineService.removeStock(medicineId,quantity);
        medicineInventoryRepository.saveAll(inventories); // saving all the updated inventories after selling the stock
        return batchDetails.toString();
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
        existingInventory.setInitialQuantity(medicineInventoryDTO.getQuantity());
        existingInventory.setExpiryDate(medicineInventoryDTO.getExpiryDate());

        return medicineInventoryRepository
                .save(existingInventory.toEntity())
                .toDTO();
    }


    private void markExpired(List<MedicineInventory> inventories) throws HmsException {
        for(MedicineInventory inventory:inventories){
            inventory.setStatus(StockStatus.EXPIRED);
        }
        medicineInventoryRepository.saveAll(inventories);
    }


    //This method is for deleting expired medicines and on this method we are going to add CRON job scheduler
    @Override
    @Scheduled(cron = "0 30 17 * * ?") // This will run every day at midnight, you can change the cron expression as per your requirement
    public void deleteExpiredMedicines() throws HmsException {
        System.out.println("Deleting expired medicines...");
        List<MedicineInventory> expiredMedicines = medicineInventoryRepository
                .findByExpiryDateLessThanEqual(LocalDate.now()); // Fetching all medicines which are expired

        for(MedicineInventory medicine:expiredMedicines) {
            //System.out.println("Removing stock for medicine ID: " + medicine.getMedicine().getId());

            medicineService.removeStock(medicine.getMedicine().getId(), medicine.getQuantity());
        } //Removing the stock of expired medicines from medicine table

        markExpired(expiredMedicines);
        // Marking the expired medicines as EXPIRED in inventory, we are not deleting the records from inventory because we need to keep the record of expired medicines for future reference and also for auditing purposes,
        // if we delete the records from inventory then we will lose the record of expired medicines and also we will not be able to track the history of expired medicines.
    }

    //problem : deletion of expired medicines from inventory and also from medicine table is not handled here, we can handle that by creating a scheduler which will run at regular intervals and check for expired medicines and delete them from inventory and also update the stock in medicine table accordingly.
    // solution : we can create a scheduler which will run at regular intervals and check for expired medicines and delete them from inventory and also update the stock in medicine table accordingly.
}
