package com.aniket.TelecomBSSBackend.Controller;

import com.aniket.TelecomBSSBackend.Entity.UsageRecord;
import com.aniket.TelecomBSSBackend.DTO.UsageRecordDTO;
import com.aniket.TelecomBSSBackend.ResponseDTO.UsageRecordResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.UsageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Tag(
        name = "Usage",
        description = "Usage tracking APIs (add usage records, fetch usage by customer and date)"
)
@RestController
@RequestMapping("/api/usage")
@RequiredArgsConstructor
public class UsageController {

    private final UsageService usageService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UsageRecordResponseDTO> addUsage(@Valid @RequestBody UsageRecordDTO dto) {
        return new ResponseEntity<>(usageService.addUsage(dto), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<UsageRecordResponseDTO>> getUsageByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(usageService.getUsageByCustomer(customerId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/customer/{customerId}/date/{date}")
    public ResponseEntity<List<UsageRecordResponseDTO>> getUsageByCustomerAndDate(
            @PathVariable Long customerId,
            @PathVariable String date
    ) {
        return ResponseEntity.ok(usageService.getUsageByCustomerAndDate(customerId, LocalDateTime.parse(date)));
    }
}
