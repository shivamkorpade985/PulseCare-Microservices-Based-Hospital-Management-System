package com.hms.appointment.service.impl;

import com.hms.appointment.clients.ProfileClient;
import com.hms.appointment.dto.*;
import com.hms.appointment.entity.Appointment;
import com.hms.appointment.enums.Status;
import com.hms.appointment.exception.HmsException;
import com.hms.appointment.repository.AppointmentRepository;
import com.hms.appointment.service.ApiService;
import com.hms.appointment.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService{

    private final AppointmentRepository appointmentRepository;
    private final ApiService apiService;
    private final ProfileClient profileClient;


    @Override
    public Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HmsException {
        Boolean doctorExists = profileClient.doctorExists(appointmentDTO.getDoctorId());

        if(doctorExists == null || !doctorExists){
            throw new HmsException("DOCTOR_NOT_FOUND");
        }

        Boolean  patientExists = profileClient.patientExists(appointmentDTO.getPatientId());
        if(patientExists == null || !patientExists){
            throw new HmsException("PATIENT_NOT_FOUND");
        }
//        appointmentDTO.setStatus(Status.SCHEDULED); by default appointment is scheduled
        return appointmentRepository.save(appointmentDTO.toEntity()).getId();
    }

    @Override
    public void rescheduleAppointment(Long appointmentId, String newDateTime) {

    }

    @Override
    public void cancelAppointment(Long appointmentId) throws HmsException {
        Appointment appointment = appointmentRepository.findById(appointmentId).
                orElseThrow(() -> new HmsException("APPOINTMENT_NOT_FOUND"));

        if(appointment.getStatus().equals(Status.CANCELLED)){
            throw new HmsException("APPOINTMENT_ALREADY_CANCELLED");
        }
        appointment.setStatus(Status.CANCELLED);
        appointmentRepository.save(appointment);
    }

    @Override
    public void completeAppointment(Long appointmentId) {

    }

    @Override
    public AppointmentDTO getAppointmentDetails(Long appointmentId) throws HmsException {

        return appointmentRepository.
                findById(appointmentId)
                .orElseThrow(() -> new HmsException("APPOINTMENT_NOT_FOUND")
                )
                .toDTO();

    }

    @Override
    public AppointmentDetails getAppointmentDetailsWithName(Long appointmentId) throws HmsException {
            AppointmentDTO appointmentDTO = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> new HmsException("APPOINTMENT_NOT_FOUND")).toDTO();

        DoctorDTO doctorDTO = profileClient.getDoctorById(appointmentDTO.getDoctorId());
        if(doctorDTO == null) {
            throw new HmsException("DOCTOR_NOT_FOUND");
        }
        PatientDTO patientDTO = profileClient.getPatientById(appointmentDTO.getPatientId());
        if(patientDTO == null) {
            throw new HmsException("PATIENT_NOT_FOUND");
        }

    return new AppointmentDetails(appointmentDTO.getId(),
            appointmentDTO.getPatientId(),
            patientDTO.getName(), patientDTO.getEmail(), patientDTO.getPhone(),
            appointmentDTO.getDoctorId(),
            doctorDTO.getName(),
            appointmentDTO.getAppointmentTime(),
            appointmentDTO.getStatus(),
            appointmentDTO.getReason(),
            appointmentDTO.getNotes());
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentsByPatientId(Long patientId) throws HmsException {
        return appointmentRepository.findAllByPatientId(patientId).stream()
                .map(appointment -> {
                    DoctorDTO doctorDTO = profileClient.getDoctorById(appointment.getDoctorId());
                    appointment.setDoctorName(doctorDTO.getName());

                    return appointment;
                }).toList();
    }

    @Override
    public List<AppointmentDetails> getAllAppointmentsByDoctorId(Long doctorId) throws HmsException {
        return appointmentRepository.findAllByDoctorId(doctorId).stream()
                .map(appointment -> {
                    PatientDTO patientDTO = profileClient.getPatientById(appointment.getPatientId());
                    appointment.setPatientName(patientDTO.getName());
                    appointment.setPatientEmail(patientDTO.getEmail());
                    appointment.setPatientPhone(patientDTO.getPhone());
                    return appointment;
                }).toList();
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws HmsException {
        return appointmentRepository.countCurrentYearMonthlyVisitsByPatientId(patientId);
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId) throws HmsException {
        return appointmentRepository.countCurrentYearMonthlyVisitsByDoctorId(doctorId);
    }

    @Override
    public List<MonthlyVisitDTO> getAppointmentCounts() throws HmsException {
        return appointmentRepository.countCurrentYearVisits();
    }

    @Override
    public List<ReasonCountDTO> getReasonsCountByPatient(Long patientId) throws HmsException {
        return appointmentRepository.countReasonsByPatientId(patientId);
    }

    @Override
    public List<ReasonCountDTO> getReasonsCountByDoctor(Long doctorId) throws HmsException {
        return appointmentRepository.countReasonsByDoctorId(doctorId);
    }

    @Override
    public List<ReasonCountDTO> getReasonsCount() throws HmsException {
        return appointmentRepository.countReasons();
    }

    @Override
    public List<AppointmentDetails> getTodaysAppointments() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        return appointmentRepository.findByAppointmentTimeBetween(startOfDay,endOfDay)
                .stream()
                .map(appointment -> {
                    PatientDTO patientDTO = profileClient.getPatientById(appointment.getPatientId());
                    DoctorDTO doctorDTO = profileClient.getDoctorById(appointment.getDoctorId());
                    return new AppointmentDetails(appointment.getId(),
                            appointment.getPatientId(),
                            patientDTO.getName(), patientDTO.getEmail(), patientDTO.getPhone(),
                            appointment.getDoctorId(),
                            doctorDTO.getName(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus(),
                            appointment.getReason(),
                            appointment.getNotes());
                })
                .toList();


    }
}
