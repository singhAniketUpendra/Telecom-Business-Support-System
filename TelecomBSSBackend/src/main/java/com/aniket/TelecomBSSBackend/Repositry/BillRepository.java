package com.aniket.TelecomBSSBackend.Repositry;

import com.aniket.TelecomBSSBackend.Entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {

    boolean existsByCustomerCustomerIdAndBillingStartAndBillingEnd(Long customerId, LocalDate start, LocalDate end);

    List<Bill> findByCustomerCustomerId(Long customerId);
}
