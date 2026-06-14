package com.hms.pharmacy.repository;

import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.enums.StockStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicineInventoryRepository extends JpaRepository<MedicineInventory,Long> {

    List<MedicineInventory> findByExpiryDateLessThanEqual(LocalDate date);

    //medicineId and expiryDate >= now and quantity > 0 order by expiryDate asc

    //select * from medicine_inventory where medicine_id = ? and expiry_date >= now() and quantity > 0 order by expiry_date asc limit 1;
    // Below method will return list of records but we need only one record so we can use findFirstBy instead of findBy and remove the limit 1 from the query
    List<MedicineInventory> findByMedicineIdAndExpiryDateGreaterThanEqualAndQuantityGreaterThanAndStatusOrderByExpiryDateAsc(Long medicineId, LocalDate date, Integer quantity, StockStatus status);

    //Below method will return list but we need only one record so we can use findFirstBy instead of findBy and remove the limit 1 from the query
    //MedicineInventory findFirstByMedicineIdAndExpiryDateGreaterThanEqualAndQuantityGreaterThanOrderByExpiryDateAsc(Long medicineId, LocalDate date, Integer quantity);

}
