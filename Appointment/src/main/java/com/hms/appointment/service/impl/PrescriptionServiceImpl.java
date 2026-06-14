package com.hms.appointment.service.impl;

import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.MedicineDTO;
import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.entity.Medicine;
import com.hms.appointment.entity.Prescription;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.repository.PrescriptionRepository;
import com.hms.appointment.service.MedicineService;
import com.hms.appointment.service.PrescriptionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional //Benefit - Ensures that all database operations within the service methods are executed within a transaction context.
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineService medicineService;
    private final ProfileClient profileClient;

    @Override
    public Long savePrescription(PrescriptionDTO request) {
        request.setPrescriptionDate(LocalDate.now());
        Long prescriptionId =  prescriptionRepository.save(request.toEntity()).getId();

        request.getMedicines().forEach(medicine -> {
            medicine.setPrescriptionId(prescriptionId);
        });

        medicineService.saveAllMedicines(request.getMedicines());
        return prescriptionId;
    }

    @Override
    public PrescriptionDTO getPrescriptionByAppointmentId(Long appointmentId) throws HmsException {
        PrescriptionDTO prescriptionDTO = prescriptionRepository.findByAppointment_Id(appointmentId)
                .orElseThrow(() -> new HmsException("PRESCRIPTION_NOT_FOUND")).toDTO();
        prescriptionDTO.setMedicines(medicineService.getAllMedicinesByPrescriptionId(prescriptionDTO.getId()));
        return prescriptionDTO;
    }

    @Override
    public PrescriptionDTO getPrescriptionById(Long id) throws HmsException {
        PrescriptionDTO dto = prescriptionRepository.findById(id)
                .orElseThrow(() -> new HmsException("PRESCRIPTION_NOT_FOUND")).toDTO();

        dto.setMedicines(medicineService.getAllMedicinesByPrescriptionId(dto.getId()));
        return dto;
    }

    @Override
    public List<PrescriptionDetails> getPrescriptionsByPatientId(Long patientId) throws HmsException {
        List<Prescription> prescriptions = prescriptionRepository.findAllByPatientId(patientId);

        List<PrescriptionDetails> prescriptionDetails = prescriptions.stream()
                .map(Prescription::toDetails)
                .toList();

        prescriptionDetails.forEach(details -> {
            details.setMedicines(medicineService.getAllMedicinesByPrescriptionId(details.getId()));
        });


        List<Long> doctorIds = prescriptionDetails.stream()
                .map(PrescriptionDetails::getDoctorId)
                .distinct()
                .toList();

        List<DoctorName> doctorNames = profileClient.getDoctorsByIds(doctorIds);

        Map<Long,String> doctorMap = doctorNames.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));

        prescriptionDetails.forEach(details -> {
            String doctorName = doctorMap.get(details.getDoctorId());
            if (doctorName != null) {
                details.setDoctorName(doctorName);
            } else {
                details.setDoctorName("Unknown Doctor");
            }

        });
        return prescriptionDetails;
    }

    @Override
    public List<MedicineDTO> getMedicinesByPatientId(Long patientId) throws HmsException {
        List<Long> prescriptionIds = prescriptionRepository.findAllPreIdsByPatient(patientId);
        return medicineService.getMedicinesByPrescriptionIds(prescriptionIds);
    }
}
