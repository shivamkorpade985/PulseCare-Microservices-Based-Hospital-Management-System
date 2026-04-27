package com.hms.profile.entity;

import com.hms.profile.dto.PatientDTO;
import com.hms.profile.enums.BloodGroup;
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
public class Patient {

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
    private String aadharNo;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;
    private String allergies;
    private String chronicDisease;


   /* @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Boolean verified = false;

    private LocalDateTime lastLoginAt; */

    public PatientDTO toDTO() {
        return new PatientDTO(this.id,this.name,this.email,this.dob,this.phone, this.address, this.aadharNo, this.bloodGroup,this.allergies,this.chronicDisease);
    }
}

