package com.hms.appointment.controller;

import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.PrescriptionDetails;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.service.ApRecordService;
import com.hms.appointment.service.PrescriptionService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/appointment/report")
@Validated
@RequiredArgsConstructor
public class ApRecordController {

    private final ApRecordService apRecordService;
    private final PrescriptionService prescriptionService;

    @PostMapping("/create")
    public ResponseEntity<Long> createApRecord(@RequestBody ApRecordDTO apRecordDTO) throws HmsException {
        return new ResponseEntity<>(apRecordService.createApRecord(apRecordDTO), HttpStatus.CREATED);
    }

    @GetMapping("/getByAppointmentId/{appointmentId}")
    public ResponseEntity<ApRecordDTO> getApRecordByAppointmentId(@PathVariable Long appointmentId) throws HmsException {
        //Here in this method we are fetching the record using appointment id without any details like doctor, patient or prescription info, only the record info will be fetched
        return new ResponseEntity<>(apRecordService.getApRecordByAppointmentId(appointmentId), HttpStatus.OK);
    }

    @GetMapping("/getDetailsByAppointmentId/{appointmentId}")
    public ResponseEntity<ApRecordDTO> getApRecordDetailsByAppointmentId(@PathVariable Long appointmentId) throws HmsException {
        //here in this method we are fetching the record details along with doctor, patient details as well as presciption related info using appointment id
        return new ResponseEntity<>(apRecordService.getApRecordDetailsByAppointmentId(appointmentId), HttpStatus.OK);
    }

    @GetMapping("/getById/{recordId}")
    //Here in this method we are fetching the record using record id without any details like doctor, patient or prescription info, only the record info will be fetched
    public ResponseEntity<ApRecordDTO> getById(@PathVariable Long recordId) throws HmsException {
        return new ResponseEntity<>(apRecordService.getApRecordById(recordId), HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateApRecord(@RequestBody ApRecordDTO apRecordDTO) throws HmsException {
        apRecordService.updateApRecord(apRecordDTO);
        return new ResponseEntity<>("Appoint Report Record of ID : "+apRecordDTO.getId()+" is updated  Successfully",HttpStatus.OK);

    }

    @GetMapping("/getRecordsByPatientId/{patientId}")
    public ResponseEntity<List<RecordDetails>> getApRecordsByPatientId(@PathVariable Long patientId) throws HmsException {
        return new ResponseEntity<>(apRecordService.getApRecordsByPatientId(patientId), HttpStatus.OK);
    }


    @GetMapping("/isRecordExists/{appointmentId}")
    public ResponseEntity<Boolean> isRecordExists(@PathVariable Long appointmentId) throws HmsException{
        return new ResponseEntity<>(apRecordService.isRecordExists(appointmentId),HttpStatus.OK);
    }

    @GetMapping("/getPresciptionsByPatientId/{patientId}")
    public ResponseEntity<List<PrescriptionDetails>> getPrescriptionsByPatientId(@PathVariable Long patientId) throws HmsException{
        return new ResponseEntity<>(prescriptionService.getPrescriptionsByPatientId(patientId),HttpStatus.OK);
    }
}
