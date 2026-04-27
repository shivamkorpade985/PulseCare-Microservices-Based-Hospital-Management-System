package com.hms.profile.service.impl;

import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.DoctorDropdownDTO;
import com.hms.profile.entity.Doctor;
import com.hms.profile.exception.HmsException;
import com.hms.profile.repository.DoctorRepository;
import com.hms.profile.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorImpl implements DoctorService {


    private final DoctorRepository doctorRepository;
    @Override
    public Long addDoctor(DoctorDTO doctorDTO) throws HmsException {
        if (doctorDTO.getEmail() != null &&
                doctorRepository.findByEmail(doctorDTO.getEmail()).isPresent()){
            throw new HmsException("DOCTOR_ALREADY_EXISTS");
        }
        if (doctorDTO.getLicenseNo() != null &&
                doctorRepository.findByLicenseNo(doctorDTO.getLicenseNo()).isPresent()){
            throw new HmsException("DOCTOR_ALREADY_EXISTS");
        }

        Doctor savedDoctor = doctorRepository.save(doctorDTO.toEntity());
        return savedDoctor.getId();
    }

    @Override
    public DoctorDTO getDoctorById(Long id) throws HmsException {
        return doctorRepository.findById(id).orElseThrow(() -> new HmsException("DOCTOR_NOT_FOUND")).toDTO();
    }

    @Override
    public DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HmsException {
        doctorRepository.findById(doctorDTO.getId()).orElseThrow(() -> new HmsException("DOCTOR_NOT_FOUND"));
        return doctorRepository.save(doctorDTO.toEntity()).toDTO();
    }

    @Override
    public Boolean doctorExists(Long id) throws HmsException {
        return doctorRepository.existsById(id);
    }

    @Override
    public List<DoctorDropdownDTO> getDoctorDropdowns() {
        return doctorRepository.findAllDoctorDropdowns()
                .stream()
                .map(d -> new DoctorDropdownDTO(d.getId(), d.getName()))
                .toList();
    }

    @Override
    public List<DoctorDropdownDTO> getDoctorsById(List<Long> ids) {

        System.out.println(ids);
        return doctorRepository.findAllDoctorDropdownsByIds(ids)
                .stream()
                .map(d -> new DoctorDropdownDTO(d.getId(), d.getName()))
                .toList();
    }

}
