//package com.hms.pharmacy.entity;
//
//import com.hms.pharmacy.enums.Status;
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//import java.time.LocalDateTime;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//
//public class Presciption {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    private Long patientId; // ID of the patient for whom the prescription is made
//    private Long doctorId; // ID of the doctor who made the prescription
//    private LocalDateTime prescribedAt;
//    private Status status; // Enum to represent the status of the prescription (e.g., ACTIVE, FULFILLED, CANCELLED)
//}
