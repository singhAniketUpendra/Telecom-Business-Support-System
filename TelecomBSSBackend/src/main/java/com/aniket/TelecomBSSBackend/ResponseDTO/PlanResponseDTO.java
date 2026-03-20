package com.aniket.TelecomBSSBackend.ResponseDTO;

import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanResponseDTO {

    private Long planId;
    private String planName;
    private PlanType planType;
    private Double price;
    private Integer validityDays;
    private Integer dataLimitMb;
    private Integer callLimit;
    private Integer smsLimit;
    private PlanStatus status;
}
