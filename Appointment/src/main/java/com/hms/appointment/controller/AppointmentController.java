package com.hms.appointment.controller;

import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.dto.ResponseDTO;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.service.AppointmentService;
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
}