package com.aniket.TelecomBSSBackend.Scheduler;

import com.aniket.TelecomBSSBackend.Entity.Subscription;
import com.aniket.TelecomBSSBackend.Enum.Subscription.SubscriptionStatus;
import com.aniket.TelecomBSSBackend.Repositry.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SubscriptionExpiryScheduler {

    private final SubscriptionRepository subscriptionRepository;

    // Runs every day at 12:05 AM
    @Scheduled(cron = "0 5 0 * * *")
    public void expireSubscriptions() {

        LocalDate today = LocalDate.now();

        List<Subscription> toExpire =
                subscriptionRepository.findByStatusAndEndDateLessThan(SubscriptionStatus.ACTIVE, today);

        if (toExpire.isEmpty()) return;

        for (Subscription s : toExpire) {
            s.setStatus(SubscriptionStatus.EXPIRED);
        }

        subscriptionRepository.saveAll(toExpire);
    }
}
