package com.hms.profile.service;

import com.hms.profile.dto.DoctorDTO;
import com.hms.profile.dto.DoctorDropdown;
import com.hms.profile.dto.DoctorDropdownDTO;
import com.hms.profile.exception.HmsException;

import javax.print.Doc;
import java.util.List;

public interface DoctorService {

    public Long addDoctor(DoctorDTO doctorDTO) throws HmsException;
    public DoctorDTO getDoctorById(Long id) throws HmsException;
    DoctorDTO updateDoctor(DoctorDTO doctorDTO) throws HmsException;
    public Boolean doctorExists(Long id) throws HmsException;
    List<DoctorDropdownDTO> getDoctorDropdowns() throws HmsException;

    List<DoctorDropdownDTO> getDoctorsById(List<Long> Ids) throws HmsException;
}
