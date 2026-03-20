package com.aniket.TelecomBSSBackend.ResponseDTO;

import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionResponseDTO {

    private Long subscriptionId;

    private Long customerId;
    private String customerName;
    private String phoneNumber;

    private Long planId;
    private String planName;
    private Double planPrice;

    private Integer remainingData;
    private Integer remainingCall;
    private Integer remainingSMS;

    private LocalDate startDate;
    private LocalDate endDate;

}
