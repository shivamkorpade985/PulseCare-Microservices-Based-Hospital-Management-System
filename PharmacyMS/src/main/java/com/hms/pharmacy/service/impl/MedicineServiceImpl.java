package com.hms.pharmacy.service.impl;

import com.hms.pharmacy.dto.MedicineDTO;
import com.hms.pharmacy.entity.Medicine;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.MedicineRepository;
import com.hms.pharmacy.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;

    @Override
    public Long addMedicine(MedicineDTO medicineDTO) throws HmsException {
        Optional<Medicine> optional = medicineRepository.
                findByNameIgnoreCaseAndDosageIgnoreCase(medicineDTO.getName(), medicineDTO.getDosage());
        if (optional.isPresent()){
            throw new HmsException("MEDICINE_ALREADY_EXISTS");
        }

        medicineDTO.setStock(0);//Initialize stock with zero when creating a medicine then from inventory methods we can add stock .
        medicineDTO.setCreatedAt(LocalDateTime.now());

        return medicineRepository.save(medicineDTO.toEntity()).getId();

    }

    @Override
    public MedicineDTO getMedicineById(Long id) throws HmsException {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new HmsException("MEDICINE_NOT_FOUND")).toDTO();
    }

    @Override
    public void updateMedicine(MedicineDTO medicineDTO) throws HmsException {
        Medicine medicine = medicineRepository.findById(medicineDTO.getId())
                .orElseThrow(() -> new HmsException("MEDICINE_NOT_FOUND"));


        //Main logic is here, if the name and dosage are not same as before then only we will check in the database, is it present or not , if not we can skip that check
        if(!(medicineDTO.getName().equalsIgnoreCase(medicine.getName()) && medicineDTO.getDosage().equalsIgnoreCase(medicine.getDosage()))){
            Optional<Medicine> optional = medicineRepository.
                    findByNameIgnoreCaseAndDosageIgnoreCase(medicineDTO.getName(), medicineDTO.getDosage());
            if (optional.isPresent()){
                throw new HmsException("MEDICINE_ALREADY_EXISTS");
            }
        }

        medicine.setName(medicineDTO.getName());
        medicine.setDosage(medicineDTO.getDosage());
        medicine.setCategory(medicineDTO.getCategory());
        medicine.setType(medicineDTO.getType());
        medicine.setManufacturer(medicineDTO.getManufacturer());
        medicine.setUnitPrice(medicineDTO.getUnitPrice());

        medicineRepository.save(medicine);

    }

    @Override
    public List<MedicineDTO> getAllMedicines() {
        return medicineRepository.findAll().stream()
                .map(Medicine ::toDTO).toList();

    }

    @Override
    public Integer getStockById(Long id) throws HmsException {

        return medicineRepository.findStockById(id)
                .orElseThrow(() -> new HmsException("MEDICINE_NOT_FOUND"));

    }

    @Override
    public Integer addStock(Long id, Integer quantity) throws HmsException {
        Medicine medicine = medicineRepository.findById(id).orElseThrow(() -> new HmsException("MEDICINE_NOT_FOUND"));
        medicine.setStock(medicine.getStock() != null ? medicine.getStock() + quantity : quantity);
        medicineRepository.save(medicine);
        return medicine.getStock();
    }

    @Override
    public Integer removeStock(Long id, Integer quantity) throws HmsException {
        Medicine medicine = medicineRepository.findById(id).orElseThrow(() -> new HmsException("MEDICINE_NOT_FOUND"));
        medicine.setStock(medicine.getStock() != null ? medicine.getStock() - quantity : 0);
        medicineRepository.save(medicine);

        return medicine.getStock();
    }
}
