package com.aniket.TelecomBSSBackend.Repositry;

import com.aniket.TelecomBSSBackend.Entity.UsageRecord;
import com.aniket.TelecomBSSBackend.Enum.Usage.UsageType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface UsageRecordRepository extends JpaRepository<UsageRecord, Long> {

    List<UsageRecord> findByCustomerCustomerId(Long customerId);

    List<UsageRecord> findByCustomerCustomerIdAndUsageDate(Long customerId, LocalDateTime usageDate);

    List<UsageRecord> findByCustomerCustomerIdAndUsageTypeAndUsageDateBetween(
            Long customerId,
            UsageType usageType,
            LocalDate startDate,
            LocalDate endDate
    );
}
