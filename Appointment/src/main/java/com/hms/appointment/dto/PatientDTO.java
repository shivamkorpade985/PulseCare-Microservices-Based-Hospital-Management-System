package com.hms.appointment.dto;

import com.hms.appointment.enums.BloodGroup;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {


    private Long id;
    private String name;
    private String email;
    private LocalDate dob;
    private String phone;
    private String address;
    private String aadhaarNo;
    private BloodGroup bloodGroup;
    private String allergies;
    private String chronicDisease;



}
