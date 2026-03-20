package com.aniket.TelecomBSSBackend.DTO;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionRequestDTO {

    @NotNull(message = "CustomerId is required")
    private Long customerId;

    @NotNull(message = "PlanId is required")
    private Long planId;
}
