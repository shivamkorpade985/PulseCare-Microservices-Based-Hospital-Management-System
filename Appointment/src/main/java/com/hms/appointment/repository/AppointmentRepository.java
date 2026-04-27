package com.hms.appointment.repository;

import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {


    @Query("SELECT new com.hms.appointment.dto.AppointmentDetails(a.id,a.patientId,null ,null ,null ,a.doctorId,null ,a.appointmentTime, a.status,a.reason,a.notes) " +
            "FROM Appointment a " +
            "WHERE a.patientId = :patientId")
    List<AppointmentDetails> findAllByPatientId(Long patientId);// used to fetch appointments for a patient

    @Query("SELECT new com.hms.appointment.dto.AppointmentDetails(a.id,a.patientId,null ,null ,null ,a.doctorId,null ,a.appointmentTime, a.status,a.reason,a.notes) " +
            "FROM Appointment a " +
            "WHERE a.doctorId = :doctorId")
    List<AppointmentDetails> findAllByDoctorId(Long doctorId);// used to fetch appointments for a doctor
}
