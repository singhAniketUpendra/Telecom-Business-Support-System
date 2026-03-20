package com.aniket.TelecomBSSBackend.DTO;

import com.aniket.TelecomBSSBackend.Enum.Usage.UsageType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsageRecordDTO {

    @NotNull(message = "CustomerId is required")
    private Long customerId;

    @NotNull(message = "Usage type is required")
    private UsageType usageType;

    @NotNull(message = "Usage value is required")
    @Positive(message = "Usage value must be greater than 0")
    private Integer value;


}
