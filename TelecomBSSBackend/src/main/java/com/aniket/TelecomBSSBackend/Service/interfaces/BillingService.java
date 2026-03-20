package com.aniket.TelecomBSSBackend.Service.interfaces;

import com.aniket.TelecomBSSBackend.DTO.BillGenerateRequestDTO;
import com.aniket.TelecomBSSBackend.ResponseDTO.BillResponseDTO;

import java.util.List;

public interface BillingService {

    BillResponseDTO generateMonthlyBill(BillGenerateRequestDTO dto);

    List<BillResponseDTO> getBillsByCustomer(Long customerId);

    void markBillPaid(Long billId);

    byte[] downloadBillPdf(Long billId);
}
