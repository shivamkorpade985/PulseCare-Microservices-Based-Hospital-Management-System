package com.hms.appointment.clients;


import com.hms.appointment.dto.DoctorDTO;
import com.hms.appointment.dto.DoctorName;
import com.hms.appointment.dto.PatientDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "ProfileMS")
public interface ProfileClient {

    @GetMapping("profile/doctor/exists/{id}")
    public Boolean doctorExists(@PathVariable Long id);

    @GetMapping("profile/patient/exists/{id}")
    public Boolean patientExists(@PathVariable Long id);

    @GetMapping("profile/patient/get/{id}")
    public PatientDTO getPatientById(@PathVariable Long id);

    @GetMapping("profile/doctor/get/{id}")
    public DoctorDTO getDoctorById(@PathVariable Long id);

    @GetMapping("profile/doctor/getDoctorsById")
    public List<DoctorName> getDoctorsByIds(@RequestParam List<Long> Ids);
}
