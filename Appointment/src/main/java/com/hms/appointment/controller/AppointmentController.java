package com.hms.appointment.controller;

import com.hms.appointment.dto.*;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.service.AppointmentService;
import com.hms.appointment.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/appointment")
@Validated
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    @PostMapping("/schedule")
    public ResponseEntity<ResponseDTO> scheduleAppointment(@RequestBody AppointmentDTO appointmentDTO) throws HmsException {

        Long appointmentId = appointmentService.scheduleAppointment(appointmentDTO);
        ResponseDTO responseDTO = new ResponseDTO("Appointment scheduled successfully with ID: " + appointmentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<AppointmentDTO> getAppointment(@PathVariable Long id) throws HmsException {

        AppointmentDTO appointmentDTO = appointmentService.getAppointmentDetails(id);
        return new ResponseEntity<>(appointmentDTO,HttpStatus.OK);
    }

    @PostMapping("/cancel/{id}")
    public ResponseEntity<ResponseDTO> cancelAppointment(@PathVariable Long id) throws HmsException {
        appointmentService.cancelAppointment(id);
        ResponseDTO responseDTO = new ResponseDTO("Appointment cancelled successfully with ID: " + id);
        return new ResponseEntity<>(responseDTO,HttpStatus.OK);
    }

    @GetMapping("/get/details/{id}")
    public ResponseEntity<AppointmentDetails> getAppointmentDetailsWithName(@PathVariable Long id) throws HmsException {
        AppointmentDetails appointmentDetails = appointmentService.getAppointmentDetailsWithName(id);
        return new ResponseEntity<>(appointmentDetails, HttpStatus.OK);
    }

    @GetMapping("/getAllByPatient/{patientId}")
    public ResponseEntity<List<AppointmentDetails>> getByPatient(@PathVariable Long patientId) throws HmsException {
        return new ResponseEntity<>(appointmentService.getAllAppointmentsByPatientId(patientId),HttpStatus.OK);

    }

    @GetMapping("/getAllByDoctor/{doctorId}")
    public ResponseEntity<List<AppointmentDetails>> getByDoctor(@PathVariable Long doctorId) throws HmsException {
        return new ResponseEntity<>(appointmentService.getAllAppointmentsByDoctorId(doctorId),HttpStatus.OK);
    }

    // Appointment counts for the current year for a patient
    @GetMapping("/countByPatient/{patientId}")
    public ResponseEntity<List<MonthlyVisitDTO>>  getAppointmentCountByPatient(@PathVariable Long patientId) throws HmsException {
        return new ResponseEntity<>(appointmentService.getAppointmentCountByPatient(patientId),HttpStatus.OK);
    }

    // Appointment counts for the current year for a doctor
     @GetMapping("/countByDoctor/{doctorId}")
    public ResponseEntity<List<MonthlyVisitDTO>>  getAppointmentCountByDoctor(@PathVariable Long doctorId) throws HmsException {
        return new ResponseEntity<>(appointmentService.getAppointmentCountByDoctor(doctorId),HttpStatus.OK);
    }

    // Appointment counts for the current year for all doctors and patients (Admin dashboard)
    @GetMapping("/visitsCount")
    public ResponseEntity<List<MonthlyVisitDTO>>  getAppointmentCountByDoctor() throws HmsException {
        return new ResponseEntity<>(appointmentService.getAppointmentCounts(),HttpStatus.OK);
    }

    // Count of reasons for appointments for a patient
    @GetMapping("/reasonsCountByPatient/{patientId}")
    public ResponseEntity<List<ReasonCountDTO>> getReasonsCountByPatient(@PathVariable Long patientId) throws HmsException{
        return new ResponseEntity<>(appointmentService.getReasonsCountByPatient(patientId),HttpStatus.OK);
    }

    // Count of reasons for appointments for a doctor
    @GetMapping("/reasonsCountByDoctor/{doctorId}")
    public ResponseEntity<List<ReasonCountDTO>> getReasonsCountByDoctor(@PathVariable Long doctorId) throws HmsException{
        return new ResponseEntity<>(appointmentService.getReasonsCountByDoctor(doctorId),HttpStatus.OK);
    }

    // Count of reasons for appointments for a doctor
    @GetMapping("/reasonsCount")
    public ResponseEntity<List<ReasonCountDTO>> getReasonsCount() throws HmsException{
        return new ResponseEntity<>(appointmentService.getReasonsCount(),HttpStatus.OK);
    }

    // Get medicines prescribed for a patient
    @GetMapping("/getMedicinesByPatient/{patientId}")
    public ResponseEntity<List<MedicineDTO>> getMedicinesByPatient(@PathVariable Long patientId) throws HmsException {
        return new ResponseEntity<>(prescriptionService.getMedicinesByPatientId(patientId),HttpStatus.OK);
    }

    @GetMapping("/today")
    public ResponseEntity<List<AppointmentDetails>> getTodaysAppointments() {
        return new ResponseEntity<>(appointmentService.getTodaysAppointments(),HttpStatus.OK);
    }
}