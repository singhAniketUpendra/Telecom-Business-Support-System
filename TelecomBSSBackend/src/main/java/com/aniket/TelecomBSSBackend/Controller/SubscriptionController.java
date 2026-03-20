package com.aniket.TelecomBSSBackend.Controller;

import com.aniket.TelecomBSSBackend.DTO.SubscriptionRequestDTO;
import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.ResponseDTO.SubscriptionResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.SubscriptionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Subscriptions",
        description = "Subscription lifecycle APIs (create subscription, fetch active subscription, expire subscription)"
)
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<SubscriptionResponseDTO> createSubscription(@Valid @RequestBody SubscriptionRequestDTO requestDTO) {
        return new ResponseEntity<>(subscriptionService.createSubscription(requestDTO), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/active/{customerId}")
    public ResponseEntity<SubscriptionResponseDTO> getActiveSubscription(@PathVariable Long customerId) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscription(customerId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SubscriptionResponseDTO>> getSubscriptionsByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByCustomer(customerId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{subscriptionId}/expire")
    public ResponseEntity<Void> expireSubscription(@PathVariable Long subscriptionId) {
        subscriptionService.expireSubscription(subscriptionId);
        return ResponseEntity.noContent().build();
    }
}
