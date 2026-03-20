package com.aniket.TelecomBSSBackend.Service.interfaces;

import com.aniket.TelecomBSSBackend.DTO.UsageRecordDTO;
import com.aniket.TelecomBSSBackend.ResponseDTO.UsageRecordResponseDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface UsageService {

    UsageRecordResponseDTO addUsage(UsageRecordDTO dto);

    List<UsageRecordResponseDTO> getUsageByCustomer(Long customerId);

    List<UsageRecordResponseDTO> getUsageByCustomerAndDate(Long customerId, LocalDateTime date);
}
