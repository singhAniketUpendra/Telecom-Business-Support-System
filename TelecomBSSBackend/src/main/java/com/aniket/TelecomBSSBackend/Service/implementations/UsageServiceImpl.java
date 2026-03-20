package com.aniket.TelecomBSSBackend.Service.implementations;

import com.aniket.TelecomBSSBackend.Entity.Customer;
import com.aniket.TelecomBSSBackend.Entity.Plan;
import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.Entity.UsageRecord;
import com.aniket.TelecomBSSBackend.DTO.UsageRecordDTO;
import com.aniket.TelecomBSSBackend.Enum.PlanEnum.PlanType;
import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import com.aniket.TelecomBSSBackend.Exceptions.InsufficientBalanceException;
import com.aniket.TelecomBSSBackend.Exceptions.ResourceNotFoundException;
import com.aniket.TelecomBSSBackend.Repositry.CustomerRepositry;
import com.aniket.TelecomBSSBackend.Repositry.SubscriptionRepository;
import com.aniket.TelecomBSSBackend.Repositry.UsageRecordRepository;
import com.aniket.TelecomBSSBackend.ResponseDTO.UsageRecordResponseDTO;
import com.aniket.TelecomBSSBackend.Service.interfaces.UsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {

    private final UsageRecordRepository usageRecordRepository;
    private final CustomerRepositry customerRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    public UsageRecordResponseDTO addUsage(UsageRecordDTO dto) {

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found with id: " + dto.getCustomerId()));

        Subscription subscription = subscriptionRepository
                .findByCustomerCustomerIdAndStatus(
                        customer.getCustomerId(),
                        SubscriptionStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("No ACTIVE subscription found. Usage not allowed."));

        Plan plan = subscription.getPlan();


        if (plan.getPlanType() == PlanType.PREPAID) {

            switch (dto.getUsageType()) {

                case DATA -> {
                    if (subscription.getRemainingData() < dto.getValue()) {
                        throw new InsufficientBalanceException("Insufficient DATA balance");
                    }
                    subscription.setRemainingData(
                            subscription.getRemainingData() - dto.getValue()
                    );
                }

                case CALL -> {
                    if (subscription.getRemainingCall() < dto.getValue()) {
                        throw new InsufficientBalanceException("Insufficient CALL balance");
                    }
                    subscription.setRemainingCall(
                            subscription.getRemainingCall() - dto.getValue()
                    );
                }

                case SMS -> {
                    if (subscription.getRemainingSMS() < dto.getValue()) {
                        throw new InsufficientBalanceException("Insufficient SMS balance");
                    }
                    subscription.setRemainingSMS(
                            subscription.getRemainingSMS() - dto.getValue()
                    );
                }
            }
        }

        subscriptionRepository.save(subscription);

        UsageRecord record = UsageRecord.builder()
                .customer(customer)
                .usageType(dto.getUsageType())
                .value(dto.getValue())
                .usageDate(LocalDate.now())
                .build();

        UsageRecord saved = usageRecordRepository.save(record);
        return mapToDTO(saved);
    }

    @Override
    public List<UsageRecordResponseDTO> getUsageByCustomer(Long customerId) {
        return usageRecordRepository.findByCustomerCustomerId(customerId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<UsageRecordResponseDTO> getUsageByCustomerAndDate(Long customerId, LocalDateTime date) {
        return usageRecordRepository.findByCustomerCustomerIdAndUsageDate(customerId, date)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    private UsageRecordResponseDTO mapToDTO(UsageRecord r) {
        return UsageRecordResponseDTO.builder()
                .usageId(r.getUsageId())
                .customerId(r.getCustomer().getCustomerId())
                .customerName(r.getCustomer().getName())
                .phoneNumber(r.getCustomer().getPhoneNumber())
                .usageType(r.getUsageType())
                .value(r.getValue())
                .usageAt(r.getCreatedAt())
                .build();
    }
}
