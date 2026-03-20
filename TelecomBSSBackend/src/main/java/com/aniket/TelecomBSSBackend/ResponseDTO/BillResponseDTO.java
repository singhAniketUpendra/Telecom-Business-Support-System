package com.aniket.TelecomBSSBackend.ResponseDTO;

import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.PaymentStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillResponseDTO {

    private Long billId;

    private Long customerId;
    private String customerName;
    private String phoneNumber;

    private LocalDate billingStart;
    private LocalDate billingEnd;

    private Double amount;
    private PaymentStatus paymentStatus;

    private LocalDateTime generatedAt;
}
