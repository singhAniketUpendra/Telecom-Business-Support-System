package com.aniket.TelecomBSSBackend.DTO;

import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanDTO {

    @NotBlank(message = "Plan name is required")
    private String planName;

    @NotNull(message = "Plan type is required")
    private PlanType planType;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Validity days is required")
    @Positive(message = "Validity days must be greater than 0")
    private Integer validityDays;

    @PositiveOrZero(message = "Data limit must be 0 or more")
    private Integer dataLimitMb;

    @PositiveOrZero(message = "Call limit must be 0 or more")
    private Integer callLimitMinute;

    @PositiveOrZero(message = "SMS limit must be 0 or more")
    private Integer smsLimitTotal;
}
