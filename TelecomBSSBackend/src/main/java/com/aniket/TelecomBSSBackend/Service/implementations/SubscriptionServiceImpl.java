package com.aniket.TelecomBSSBackend.Service.implementations;
import com.aniket.TelecomBSSBackend.DTO.SubscriptionRequestDTO;
import com.aniket.TelecomBSSBackend.Entity.Customer;
import com.aniket.TelecomBSSBackend.Entity.Plan;
import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanStatus;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import com.aniket.TelecomBSSBackend.Exceptions.DuplicateResourceException;
import com.aniket.TelecomBSSBackend.Exceptions.ResourceNotFoundException;
import com.aniket.TelecomBSSBackend.Repositry.CustomerRepositry;
import com.aniket.TelecomBSSBackend.Repositry.PlanRepository;
import com.aniket.TelecomBSSBackend.Repositry.SubscriptionRepository;
import com.aniket.TelecomBSSBackend.ResponseDTO.SubscriptionResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.SubscriptionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CustomerRepositry customerRepository;
    private final PlanRepository planRepository;

    @Override
    public SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO requestDTO) {

        Customer customer = customerRepository.findById(requestDTO.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + requestDTO.getCustomerId()));

        Plan plan = planRepository.findById(requestDTO.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Plan not found with id: " + requestDTO.getPlanId()));

        if (plan.getStatus() != PlanStatus.ACTIVE) {
            throw new DuplicateResourceException("Cannot subscribe to an INACTIVE plan");
        }

        Optional<Subscription> lastSubOpt =
                subscriptionRepository
                        .findFirstByCustomerCustomerIdOrderByEndDateDesc(
                                customer.getCustomerId()
                        );

        SubscriptionStatus status;
        LocalDate startDate;

        if (lastSubOpt.isPresent()) {

            Subscription lastSub = lastSubOpt.get();

            status = SubscriptionStatus.PENDING;
            startDate = lastSub.getEndDate().plusDays(1);

        } else {

            status = SubscriptionStatus.ACTIVE;
            startDate = LocalDate.now();
        }

        LocalDate endDate = startDate.plusDays(plan.getValidityDays());

        Subscription.SubscriptionBuilder builder = Subscription.builder()
                .customer(customer)
                .plan(plan)
                .startDate(startDate)
                .endDate(endDate)
                .status(status);

        // PREPAID vs POSTPAID LOGIC
        if (plan.getPlanType() == PlanType.PREPAID) {

            builder
                    .remainingData(plan.getDataLimitMb())
                    .remainingCall(plan.getCallLimitMinute())
                    .remainingSMS(plan.getSmsLimitTotal());

        } else { // POSTPAID

            builder
                    .remainingData(null)
                    .remainingCall(null)
                    .remainingSMS(null);
        }

        Subscription saved = subscriptionRepository.save(builder.build());

        return mapToDTO(saved);
    }


    @Override
    public SubscriptionResponseDTO getActiveSubscription(Long customerId) {

        Subscription sub = subscriptionRepository
                .findByCustomerCustomerIdAndStatus(
                        customerId,
                        SubscriptionStatus.ACTIVE
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No ACTIVE subscription found for customerId: " + customerId));

        return mapToDTO(sub);
    }

    @Override
    public List<SubscriptionResponseDTO> getSubscriptionsByCustomer(Long customerId) {
        return subscriptionRepository.findByCustomerCustomerId(customerId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    @Override
    public void expireSubscription(Long subscriptionId) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subscription not found with id: " + subscriptionId));

        // Already expired → nothing to do
        if (subscription.getStatus() == SubscriptionStatus.EXPIRED) {
            throw new DuplicateResourceException("Subscription already expired");
        }

        boolean wasActive = subscription.getStatus() == SubscriptionStatus.ACTIVE;

        // 1. Expire this subscription
        subscription.setStatus(SubscriptionStatus.EXPIRED);
        subscriptionRepository.save(subscription);

        // 2. If it was ACTIVE, activate next PENDING
        if (wasActive) {
            subscriptionRepository
                    .findFirstByCustomerCustomerIdAndStatusOrderByStartDateAsc(
                            subscription.getCustomer().getCustomerId(),
                            SubscriptionStatus.PENDING
                    )
                    .ifPresent(next -> {
                        next.setStatus(SubscriptionStatus.ACTIVE);
                        subscriptionRepository.save(next);
                    });
        }
    }

    private SubscriptionResponseDTO mapToDTO(Subscription s) {
        return SubscriptionResponseDTO.builder()
                .subscriptionId(s.getSubscriptionId())

                .customerId(s.getCustomer().getCustomerId())
                .customerName(s.getCustomer().getName())
                .phoneNumber(s.getCustomer().getPhoneNumber())

                .planId(s.getPlan().getPlanId())
                .planName(s.getPlan().getPlanName())
                .planPrice(s.getPlan().getPrice())

                .remainingData(s.getRemainingData())
                .remainingCall(s.getRemainingCall())
                .remainingSMS(s.getRemainingSMS())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())

                .build();
    }
}
