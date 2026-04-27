package com.hms.appointment.service.impl;

import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.PrescriptionDTO;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.entity.ApRecord;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.repository.ApRecordRepository;
import com.hms.appointment.service.ApRecordService;
import com.hms.appointment.service.PrescriptionService;
import com.hms.appointment.utility.StringListConverter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ApRecordServiceImpl implements ApRecordService {

    private final ApRecordRepository apRecordRepository;
    private final PrescriptionService prescriptionService;
    private final ProfileClient profileClient;

    @Override
    public Long createApRecord(ApRecordDTO apRecordDTO) throws HmsException {

        Optional<ApRecord> existingRecord = apRecordRepository.findByAppointment_Id(apRecordDTO.getAppointmentId());
        if (existingRecord.isPresent()) {
            throw new HmsException("APPOINTMENT_RECORD_ALREADY_EXISTS");
        }

        apRecordDTO.setCreatedAt(LocalDateTime.now());
        Long id = apRecordRepository.save(apRecordDTO.toEntity()).getId();
        if (apRecordDTO.getPrescription() != null) {
           apRecordDTO.getPrescription().setAppointmentId(apRecordDTO.getAppointmentId());
           prescriptionService.savePrescription(apRecordDTO.getPrescription()); //Means while creating appointment record prescription is also created
        }
        return id;

    }

    @Override
    public void updateApRecord(ApRecordDTO apRecordDTO) throws HmsException {
        ApRecord existingRecord = apRecordRepository.findById(apRecordDTO.getId())
                .orElseThrow(() -> new HmsException("APPOINTMENT_RECORD_NOT_FOUND"));

        if(apRecordDTO.getNotes() != null){
            existingRecord.setNotes(apRecordDTO.getNotes());
        }

        if(apRecordDTO.getDiagnosis() != null){
        existingRecord.setDiagnosis(apRecordDTO.getDiagnosis());
        }

        if (apRecordDTO.getFollowUpDate() != null) {
            existingRecord.setFollowUpDate(apRecordDTO.getFollowUpDate());
        }
        if (apRecordDTO.getSymptoms() != null) {
            existingRecord.setSymptoms(StringListConverter.convertListToString(apRecordDTO.getSymptoms()));
        }

        if (apRecordDTO.getTests() != null) {
            existingRecord.setTests(StringListConverter.convertListToString(apRecordDTO.getTests()));
        }
         if(apRecordDTO.getReferral() != null) {
             existingRecord.setReferral(apRecordDTO.getReferral());
         }

        // ============================
        // ✅ PRESCRIPTION UPDATE LOGIC
        // ============================
        // Do it later
        /*if (apRecordDTO.getPrescription() != null) {

            PrescriptionDTO prescriptionDTO = apRecordDTO.getPrescription();

            // 👉 Case 1: Existing Prescription → UPDATE
            if (apRecordDTO.getPrescription() != null) {
                prescriptionDTO.setId(
            }

            // 👉 Always bind correct appointment
            prescriptionDTO.setAppointmentId(existingRecord.getAppointment().getId());

            // 👉 Save (handles both create & update)
            PrescriptionDTO savedPrescription = prescriptionService.savePrescription(prescriptionDTO);

            // 👉 Update reference in AP record
            existingRecord.setPrescriptionId(savedPrescription.getId());
        }*/


        apRecordRepository.save(existingRecord);
    }

    @Override
    public ApRecordDTO getApRecordByAppointmentId(Long appointmentId) throws HmsException {
        return apRecordRepository.findByAppointment_Id(appointmentId).orElseThrow(() -> new HmsException("APPOINTMENT_RECORD_NOT_FOUND")).toDTO();
    }

    @Override
    public ApRecordDTO getApRecordDetailsByAppointmentId(Long appointmentId) throws HmsException {
        ApRecordDTO record = apRecordRepository.findByAppointment_Id(appointmentId)
                .orElseThrow(() -> new HmsException("APPOINTMENT_RECORD_NOT_FOUND")).toDTO();

            record.setPrescription(prescriptionService.getPrescriptionByAppointmentId(appointmentId));
        return record;
    }

    @Override
    public ApRecordDTO getApRecordById(Long id) throws HmsException {
        return apRecordRepository.findById(id).orElseThrow(() -> new HmsException("APPOINTMENT_RECORD_NOT_FOUND")).toDTO();
    }


    //Toughest Method i have written in this project, here we are fetching all the appointment records of a patient and then we are fetching the doctor names from profile service and setting it in the record details and returning the list of record details to the controller.
    @Override
    public List<RecordDetails> getApRecordsByPatientId(Long patientId) throws HmsException {
        List<ApRecord> records = apRecordRepository.findByPatientId(patientId);
        List<RecordDetails> recordDetailsList = records.stream()
                .map(ApRecord::toRecordDetails)
                .toList(); // Placeholder for doctor name, you can fetch it from Doctor service if needed

        List<Long> doctorIds = recordDetailsList.stream()
                .map(RecordDetails::getDoctorId)
                .distinct()
                .toList();
        List<DoctorName> doctors = profileClient.getDoctorsByIds(doctorIds);
        Map<Long, String> doctorMap = doctors
                .stream()
                .collect(java.util.stream.Collectors.toMap(DoctorName::getId, DoctorName::getName));

        recordDetailsList.forEach(record -> {
            String doctorName = doctorMap.get(record.getDoctorId());
            if (doctorName != null) {
                record.setDoctorName(doctorName);
            } else {
                record.setDoctorName("Unknown Doctor");
            }
        });

        return recordDetailsList;
    }

    @Override
    public Boolean isRecordExists(Long appointmentId) throws HmsException {

        return apRecordRepository.existsByAppointment_Id(appointmentId);
    }
}