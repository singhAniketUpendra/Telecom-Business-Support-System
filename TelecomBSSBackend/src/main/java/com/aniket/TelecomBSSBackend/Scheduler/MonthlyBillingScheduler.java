package com.aniket.TelecomBSSBackend.Scheduler;

import com.aniket.TelecomBSSBackend.DTO.BillGenerateRequestDTO;
import com.aniket.TelecomBSSBackend.Entity.Customer;
import com.aniket.TelecomBSSBackend.Enum.CustomerEnum.CustomerType;
import com.aniket.TelecomBSSBackend.Repositry.CustomerRepositry;
import com.aniket.TelecomBSSBackend.Service.interfaces.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MonthlyBillingScheduler {

    private final CustomerRepositry customerRepository;
    private final BillingService billingService;

    // Runs on 1st day of every month at 12:10 AM
    @Scheduled(cron = "0 10 0 1 * *")
    public void generateBillsForPreviousMonth() {

        YearMonth prev = YearMonth.from(LocalDate.now().minusMonths(1));
        int year = prev.getYear();
        int month = prev.getMonthValue();

        // Generate bills for all POSTPAID customers
        List<Customer> customers = customerRepository.findAll();
        for (Customer c : customers) {
            if (c.getCustomerType() == CustomerType.POSTPAID) {
                try {
                    billingService.generateMonthlyBill(
                            BillGenerateRequestDTO.builder()
                                    .customerId(c.getCustomerId())
                                    .year(year)
                                    .month(month)
                                    .build()
                    );
                } catch (Exception ignored) {
                    // ignore failures to avoid breaking scheduler run
                    // (e.g., bill already exists, no active subscription)
                }
            }
        }
    }
}
