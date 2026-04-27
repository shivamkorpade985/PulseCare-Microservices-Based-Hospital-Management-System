package com.hms.profile.entity;

import com.hms.profile.dto.DoctorDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private LocalDate dob;
    private String phone;
    private String address;

    @Column(unique = true)
    private String licenseNo;
    private String specialization;
    private String department;

    private Integer totalExp;// in years

    public DoctorDTO toDTO(){
        return new DoctorDTO(this.id, this.name, this.email, this.dob, this.phone, this.address, this.licenseNo, this.specialization,this.department,this.totalExp);
    }

}
