package com.hms.appointment.service;

import com.hms.appointment.dto.AppointmentDTO;
import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.dto.MonthlyVisitDTO;
import com.hms.appointment.dto.ReasonCountDTO;
import com.hms.appointment.exception.HmsException;

import java.util.List;

public interface AppointmentService{

    Long scheduleAppointment(AppointmentDTO appointmentDTO) throws HmsException;
    void rescheduleAppointment(Long appointmentId, String newDateTime);

    void cancelAppointment(Long appointmentId) throws HmsException;
    void completeAppointment(Long appointmentId);
    AppointmentDTO getAppointmentDetails(Long appointmentId) throws HmsException;
    AppointmentDetails getAppointmentDetailsWithName(Long appointmentId) throws HmsException;

    List<AppointmentDetails> getAllAppointmentsByPatientId(Long patientId) throws HmsException;
    List<AppointmentDetails> getAllAppointmentsByDoctorId(Long doctorId) throws HmsException;

    // ------------------------------------------------ Analytics ----------------------------------------------
    List<MonthlyVisitDTO> getAppointmentCountByPatient(Long patientId) throws HmsException;
    List<MonthlyVisitDTO> getAppointmentCountByDoctor(Long doctorId) throws HmsException;
    List<MonthlyVisitDTO> getAppointmentCounts() throws HmsException;

    List<ReasonCountDTO> getReasonsCountByPatient(Long patientId) throws HmsException;
    List<ReasonCountDTO> getReasonsCountByDoctor(Long doctorId) throws HmsException;
    List<ReasonCountDTO> getReasonsCount() throws HmsException;

    List<AppointmentDetails> getTodaysAppointments();
}
