package com.aniket.TelecomBSSBackend.ResponseDTO;

import com.aniket.TelecomBSSBackend.Enum.Usage.UsageType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsageRecordResponseDTO {

    private Long usageId;

    private Long customerId;
    private String customerName;
    private String phoneNumber;

    private UsageType usageType;
    private Integer value;

    private LocalDateTime usageAt;

}
