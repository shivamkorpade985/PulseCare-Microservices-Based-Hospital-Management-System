package com.hms.appointment.service;

import com.hms.appointment.dto.ApRecordDTO;
import com.hms.appointment.dto.RecordDetails;
import com.hms.appointment.exception.HmsException;

import java.util.List;
import java.util.function.BooleanSupplier;

public interface ApRecordService {

    public Long createApRecord(ApRecordDTO apRecordDTO) throws HmsException;

    public void updateApRecord(ApRecordDTO apRecordDTO) throws HmsException;

    public ApRecordDTO getApRecordByAppointmentId(Long appointmentId) throws HmsException;

    //when we want to get appointment record only not with prescription and other details like medicine etc.
    public ApRecordDTO getApRecordDetailsByAppointmentId(Long appointmentId) throws HmsException;
    public ApRecordDTO getApRecordById(Long id) throws HmsException;

    List<RecordDetails> getApRecordsByPatientId(Long patientId) throws HmsException;

    Boolean isRecordExists(Long appointmentId) throws HmsException;
}
