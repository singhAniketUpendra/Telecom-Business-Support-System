package com.aniket.TelecomBSSBackend.Service.interfaces;

import com.aniket.TelecomBSSBackend.DTO.SubscriptionRequestDTO;
import com.aniket.TelecomBSSBackend.ResponseDTO.SubscriptionResponseDTO;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO);

    SubscriptionResponseDTO getActiveSubscription(Long customerId);

    List<SubscriptionResponseDTO> getSubscriptionsByCustomer(Long customerId);

    void expireSubscription(Long subscriptionId);
}