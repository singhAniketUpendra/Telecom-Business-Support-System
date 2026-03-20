package com.aniket.TelecomBSSBackend.ResponseDTO;

import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerStatus;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerResponseDTO {

    private Long customerId;
    private String name;
    private String email;
    private String phoneNumber;
    private CustomerType customerType;
    private CustomerStatus status;
}
