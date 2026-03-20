package com.aniket.TelecomBSSBackend.Controller;

import com.aniket.TelecomBSSBackend.DTO.BillGenerateRequestDTO;
import com.aniket.TelecomBSSBackend.ResponseDTO.BillResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.BillingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@Tag(name = "Billing", description = "Monthly bill generation, payment, and PDF download")
@RestController
@RequestMapping("/api/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/generate")
    public ResponseEntity<BillResponseDTO> generateBill(@Valid @RequestBody BillGenerateRequestDTO dto) {
        return new ResponseEntity<>(billingService.generateMonthlyBill(dto), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BillResponseDTO>> getBills(@PathVariable Long customerId) {
        return ResponseEntity.ok(billingService.getBillsByCustomer(customerId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @PutMapping("/{billId}/pay")
    public ResponseEntity<Void> payBill(@PathVariable Long billId) {
        billingService.markBillPaid(billId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/{billId}/pdf")
    public ResponseEntity<byte[]> downloadBillPdf(@PathVariable Long billId) {

        byte[] pdfBytes = billingService.downloadBillPdf(billId);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=bill-" + billId + ".pdf")
                .header("Content-Type", "application/pdf")
                .body(pdfBytes);
    }
}
