package com.example.parking.service;

import com.example.parking.dto.request.ParkingEntryRequestDTO;
import com.example.parking.dto.request.ParkingExitRequestDTO;
import com.example.parking.dto.response.ParkingRecordResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ParkingRecordService {

    ParkingRecordResponseDTO registerEntry(ParkingEntryRequestDTO requestDTO);

    ParkingRecordResponseDTO registerExit(ParkingExitRequestDTO requestDTO);

    ParkingRecordResponseDTO getRecordById(Long id);

    List<ParkingRecordResponseDTO> getActiveRecords();

    Page<ParkingRecordResponseDTO> getAllRecords(Pageable pageable);

    ParkingRecordResponseDTO previewExitFee(Long recordId);

    void checkAndUpdateOverdueRecords();
}
