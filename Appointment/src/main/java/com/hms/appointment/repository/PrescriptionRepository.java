package com.hms.appointment.repository;

import com.hms.appointment.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    //Method to find Prescription by Appointment ID
    Optional<Prescription> findByAppointment_Id(Long appointmentId);

    //Method to find All Prescriptions by Patient ID
    List<Prescription> findAllByPatientId(Long patientId);

    @Query("SELECT p.id FROM Prescription p WHERE p.patientId = :patientId")
    List<Long> findAllPreIdsByPatient(Long patientId);
}
