package com.aniket.TelecomBSSBackend.Repositry;

import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByCustomerCustomerIdAndStatus(
            Long customerId,
            SubscriptionStatus status
    );

    Optional<Subscription> findFirstByCustomerCustomerIdAndStatusOrderByStartDateAsc(
            Long customerId,
            SubscriptionStatus status
    );

    List<Subscription> findByCustomerCustomerId(Long customerId);

    Optional<Subscription>
    findFirstByCustomerCustomerIdOrderByEndDateDesc(Long customerId);


    List<Subscription> findByStatusAndEndDateLessThan(
            SubscriptionStatus status,
            LocalDate date
    );
}
