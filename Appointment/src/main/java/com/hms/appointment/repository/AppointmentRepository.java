package com.hms.appointment.repository;

import com.hms.appointment.dto.AppointmentDetails;
import com.hms.appointment.dto.MonthlyVisitDTO;
import com.hms.appointment.dto.ReasonCountDTO;
import com.hms.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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

    @Query("select new com.hms.appointment.dto.MonthlyVisitDTO(CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String ), COUNT(a)) from Appointment a " +
            "where a.doctorId = :doctorId and FUNCTION('YEAR',(a.appointmentTime)) = FUNCTION('YEAR', (CURRENT_DATE)) " +
            "group by FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String)" +
            " order by FUNCTION('MONTH', a.appointmentTime)")
    List<MonthlyVisitDTO> countCurrentYearMonthlyVisitsByDoctorId(Long doctorId);// used to fetch monthly visit count for a doctor for current year

    @Query("select new com.hms.appointment.dto.MonthlyVisitDTO(CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String ), COUNT(a)) from Appointment a " +
            "where a.patientId = :patientId and FUNCTION('YEAR', (a.appointmentTime)) =FUNCTION( 'YEAR', (CURRENT_DATE)) " +
            "group by FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String)" +
            " order by FUNCTION('MONTH', a.appointmentTime)")
     List<MonthlyVisitDTO> countCurrentYearMonthlyVisitsByPatientId(Long patientId);// used to fetch monthly visit count for a patient for current year

    @Query("select new com.hms.appointment.dto.MonthlyVisitDTO(CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String ), COUNT(a)) from Appointment a " +
            "where FUNCTION('YEAR', (a.appointmentTime)) =FUNCTION( 'YEAR', (CURRENT_DATE)) " +
            "group by FUNCTION('MONTH', a.appointmentTime), CAST(FUNCTION('MONTHNAME', a.appointmentTime) as String)" +
            " order by FUNCTION('MONTH', a.appointmentTime)")
    List<MonthlyVisitDTO> countCurrentYearVisits();

    @Query("select new com.hms.appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) from Appointment a " +
            "where a.patientId = :patientId group by a.reason")
    List<ReasonCountDTO> countReasonsByPatientId(Long patientId);// used to fetch count of reasons for appointments for a doctor


    @Query("select new com.hms.appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) from Appointment a " +
            "where a.doctorId = :doctorId group by a.reason")
    List<ReasonCountDTO> countReasonsByDoctorId(Long doctorId);// used to fetch count of reasons for appointments for a doctor

    @Query("select new com.hms.appointment.dto.ReasonCountDTO(a.reason, COUNT(a)) from Appointment a " +
            "group by a.reason")
    List<ReasonCountDTO> countReasons();


    public List<Appointment> findByAppointmentTimeBetween(LocalDateTime startOfDay, LocalDateTime endOfDay);
}
